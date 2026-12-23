#!/usr/bin/env python3
"""
APE 8 - Sincronización de relojes en sistemas distribuidos.
Algoritmos físicos: Cristian y Berkeley. Algoritmos lógicos: Lamport y Vectores de Tiempo.

Patrones de diseño:
  - Strategy : cada algoritmo implementa Algoritmo.ejecutar().
  - Factory  : FabricaAlgoritmos crea el algoritmo pedido por nombre.
  - Observer : Publicador notifica cada evento a la consola y a un archivo .log.
  - Singleton: RelojSistema es el único punto que lee o modifica la hora del SO.
"""
import argparse
import json
import random
import socket
import subprocess
import threading
import time
from abc import ABC, abstractmethod
from datetime import datetime
from pathlib import Path

BASE = Path(__file__).resolve().parent
CFG = json.loads((BASE / "nodos.json").read_text())
NODOS = {int(k): ip for k, ip in CFG["nodos"].items()}
COORDINADOR = int(CFG["coordinador"])
PUERTOS = {"cristian": 5001, "berkeley": 5002, "lamport": 5003, "vectores": 5004}


def hora(ts: float) -> str:
    return datetime.fromtimestamp(ts).strftime("%H:%M:%S.%f")[:-3]


# ------------------------------ Observer ------------------------------
class Observador(ABC):
    @abstractmethod
    def notificar(self, nodo: int, evento: str, detalle: str) -> None: ...


class ConsolaObserver(Observador):
    def notificar(self, nodo, evento, detalle):
        print(f"[{hora(time.time())}] PC{nodo} | {evento:<12} | {detalle}", flush=True)


class ArchivoObserver(Observador):
    def __init__(self, ruta: Path):
        self.ruta = ruta

    def notificar(self, nodo, evento, detalle):
        with self.ruta.open("a", encoding="utf-8") as f:
            f.write(f"{time.time():.6f};PC{nodo};{evento};{detalle}\n")


class Publicador:
    def __init__(self):
        self._observadores = []
        self._lock = threading.Lock()

    def suscribir(self, observador: Observador):
        self._observadores.append(observador)

    def log(self, nodo, evento, detalle=""):
        with self._lock:
            for obs in self._observadores:
                obs.notificar(nodo, evento, detalle)


# ------------------------------ Singleton ------------------------------
class RelojSistema:
    _instancia = None

    def __new__(cls):
        if cls._instancia is None:
            cls._instancia = super().__new__(cls)
        return cls._instancia

    def ahora(self) -> float:
        return time.time()

    def fijar(self, ts: float) -> None:
        subprocess.run(["date", "-s", f"@{ts:.6f}"], check=True, stdout=subprocess.DEVNULL)

    def desplazar(self, segundos: float) -> None:
        self.fijar(time.time() + segundos)


# ------------------------------ Strategy ------------------------------
class Algoritmo(ABC):
    nombre = ""

    def __init__(self, nodo_id: int, rol: str, pub: Publicador):
        self.id, self.rol, self.pub = nodo_id, rol, pub
        self.reloj = RelojSistema()
        self.puerto = PUERTOS[self.nombre]

    def log(self, evento, detalle=""):
        self.pub.log(self.id, evento, detalle)

    @staticmethod
    def udp(puerto=None):
        s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        s.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        if puerto is not None:
            s.bind(("0.0.0.0", puerto))
        return s

    @abstractmethod
    def ejecutar(self) -> None: ...


class Cristian(Algoritmo):
    """Cliente-servidor sobre UDP: Nuevo_Tiempo = t2 + RTT/2."""
    nombre = "cristian"

    def ejecutar(self):
        self._servidor() if self.rol == "servidor" else self._cliente()

    def _servidor(self):
        s = self.udp(self.puerto)
        self.log("INICIO", f"Servidor de tiempo UDP en puerto {self.puerto}")
        while True:
            datos, origen = s.recvfrom(1024)
            t2 = self.reloj.ahora()
            pedido = json.loads(datos)
            s.sendto(json.dumps({"tipo": "TIME_RES", "t2": t2}).encode(), origen)
            self.log("RESPUESTA", f"a PC{pedido['origen']} ({origen[0]}) t2={hora(t2)} ({t2:.6f})")

    def _consultar(self, s, destino):
        t1 = self.reloj.ahora()
        s.sendto(json.dumps({"tipo": "TIME_REQ", "origen": self.id, "t1": t1}).encode(), destino)
        datos, _ = s.recvfrom(1024)
        t3 = self.reloj.ahora()
        return t1, json.loads(datos)["t2"], t3

    def _cliente(self):
        s = self.udp()
        s.settimeout(5)
        destino = (NODOS[COORDINADOR], self.puerto)
        self.log("HORA LOCAL", f"{hora(self.reloj.ahora())} (antes de sincronizar)")
        t1, t2, t3 = self._consultar(s, destino)
        rtt = t3 - t1
        delay = rtt / 2
        nuevo = t2 + delay
        self.log("t1", f"{hora(t1)}  envío de la solicitud (reloj local)")
        self.log("t2", f"{hora(t2)}  hora del servidor PC{COORDINADOR}")
        self.log("t3", f"{hora(t3)}  llegada de la respuesta (reloj local)")
        self.log("RTT", f"t3 - t1 = {rtt * 1000:.3f} ms")
        self.log("DELAY", f"RTT / 2 = {delay * 1000:.3f} ms")
        self.log("NUEVO", f"t2 + Delay = {hora(nuevo)}")
        self.log("OFFSET", f"corrección aplicada = {nuevo - t3:+.3f} s")
        self.reloj.fijar(nuevo + (self.reloj.ahora() - t3))
        self.log("AJUSTADO", f"hora del sistema ahora: {hora(self.reloj.ahora())}")
        # Verificación: diferencia residual con el servidor después del ajuste
        t1, t2, t3 = self._consultar(s, destino)
        error = (t1 + t3) / 2 - t2
        self.log("VERIFICACION", f"diferencia con el servidor tras el ajuste = {error * 1000:+.3f} ms")


class Berkeley(Algoritmo):
    """Maestro-esclavo sobre TCP: promedio de relojes y orden de ajuste."""
    nombre = "berkeley"

    def ejecutar(self):
        self._coordinador() if self.rol == "coordinador" else self._esclavo()

    @staticmethod
    def _enviar(f, msg):
        f.write(json.dumps(msg) + "\n")
        f.flush()

    def _esclavo(self):
        srv = socket.create_server(("0.0.0.0", self.puerto))
        self.log("INICIO", f"Esclavo esperando al coordinador en TCP {self.puerto}")
        self.log("HORA LOCAL", hora(self.reloj.ahora()))
        while True:
            conn, origen = srv.accept()
            with conn, conn.makefile("rw", encoding="utf-8") as f:
                for linea in f:
                    msg = json.loads(linea)
                    if msg["tipo"] == "GET_TIME":
                        t = self.reloj.ahora()
                        self._enviar(f, {"tipo": "TIME", "origen": self.id, "t": t})
                        self.log("HORA ENVIADA", f"{hora(t)} al coordinador {origen[0]}")
                    elif msg["tipo"] == "ADJUST":
                        antes = self.reloj.ahora()
                        self.reloj.desplazar(msg["ajuste"])
                        self.log("AJUSTE", f"{msg['ajuste']:+.3f} s | {hora(antes)} -> {hora(self.reloj.ahora())}")

    def _coordinador(self):
        esclavos = [n for n in sorted(NODOS) if n != self.id]
        diferencias = {self.id: 0.0}
        canales = {}
        self.log("HORA LOCAL", f"{hora(self.reloj.ahora())} (coordinador)")
        for n in esclavos:
            conn = socket.create_connection((NODOS[n], self.puerto), timeout=5)
            f = conn.makefile("rw", encoding="utf-8")
            t0 = self.reloj.ahora()
            self._enviar(f, {"tipo": "GET_TIME", "origen": self.id})
            resp = json.loads(f.readline())
            t1 = self.reloj.ahora()
            rtt = t1 - t0
            diferencias[n] = (resp["t"] + rtt / 2) - t1   # se compensa la mitad del RTT
            canales[n] = (conn, f)
            self.log("RESPUESTA", f"PC{n} hora={hora(resp['t'])} RTT={rtt * 1000:.3f} ms "
                                  f"diferencia={diferencias[n]:+.3f} s")
        promedio = sum(diferencias.values()) / len(diferencias)
        self.log("PROMEDIO", f"diferencia promedio de {len(diferencias)} relojes = {promedio:+.3f} s")
        for n, (conn, f) in canales.items():
            ajuste = promedio - diferencias[n]
            self._enviar(f, {"tipo": "ADJUST", "ajuste": ajuste})
            self.log("ORDEN", f"PC{n}: ajusta tu reloj sumando {ajuste:+.3f} s")
            f.close()
            conn.close()
        antes = self.reloj.ahora()
        self.reloj.desplazar(promedio)
        self.log("AJUSTE", f"{promedio:+.3f} s | {hora(antes)} -> {hora(self.reloj.ahora())}")


class Lamport(Algoritmo):
    """Chat UDP con reloj lógico escalar: L = max(L, L_recibido) + 1."""
    nombre = "lamport"

    def __init__(self, *args):
        super().__init__(*args)
        self.L = 0
        self.lock = threading.Lock()
        self.sock = self.udp(self.puerto)

    def _escuchar(self):
        while True:
            datos, _ = self.sock.recvfrom(1024)
            msg = json.loads(datos)
            with self.lock:
                anterior = self.L
                self.L = max(self.L, msg["L"]) + 1
                self.log("RECIBE", f"de PC{msg['origen']} L={msg['L']} '{msg['texto']}' "
                                   f"| max({anterior},{msg['L']})+1 = {self.L}")

    def _enviar(self, destino, texto):
        with self.lock:
            self.L += 1
            msg = {"tipo": "LAMPORT", "origen": self.id, "L": self.L, "texto": texto}
            self.sock.sendto(json.dumps(msg).encode(), (NODOS[destino], self.puerto))
            self.log("ENVIA", f"a PC{destino} L={self.L} '{texto}'")

    def ejecutar(self):
        threading.Thread(target=self._escuchar, daemon=True).start()
        self.log("INICIO", f"Chat Lamport UDP {self.puerto}, L={self.L}")
        input("Con los 3 nodos escuchando, presiona ENTER para enviar 3 mensajes...\n")
        otros = [n for n in sorted(NODOS) if n != self.id]
        for i in range(3):
            time.sleep(random.uniform(0.3, 2.0))
            self._enviar(otros[i % len(otros)], f"msg{i + 1} de PC{self.id}")
        self.log("ESPERA", "escuchando mensajes (Ctrl+C para terminar)")
        try:
            while True:
                time.sleep(1)
        finally:
            self.log("FIN", f"reloj lógico final L={self.L}")


class Vectores(Algoritmo):
    """Vectores de tiempo sobre UDP, con detección de eventos concurrentes."""
    nombre = "vectores"

    def __init__(self, *args):
        super().__init__(*args)
        self.orden = sorted(NODOS)
        self.pos = self.orden.index(self.id)
        self.V = [0] * len(self.orden)
        self.recibidos = []
        self.lock = threading.Lock()
        self.sock = self.udp(self.puerto)

    @staticmethod
    def relacion(a, b):
        if a == b:
            return "iguales"
        if all(x <= y for x, y in zip(a, b)):
            return "A -> B (A ocurrió antes que B)"
        if all(x >= y for x, y in zip(a, b)):
            return "B -> A (B ocurrió antes que A)"
        return "A || B  CONCURRENTES"

    def _escuchar(self):
        while True:
            datos, _ = self.sock.recvfrom(1024)
            msg = json.loads(datos)
            with self.lock:
                anterior = list(self.V)
                self.V = [max(w, v) for w, v in zip(self.V, msg["V"])]
                self.V[self.pos] += 1
                self.recibidos.append((msg["origen"], msg["V"]))
                self.log("RECIBE", f"de PC{msg['origen']} V={msg['V']} '{msg['texto']}' "
                                   f"| max({anterior},{msg['V']}) +1 -> {self.V}")

    def _local(self):
        with self.lock:
            self.V[self.pos] += 1
            self.log("EVENTO", f"evento local -> {self.V}")

    def _enviar(self, destino, texto):
        with self.lock:
            self.V[self.pos] += 1
            msg = {"tipo": "VECTOR", "origen": self.id, "V": list(self.V), "texto": texto}
            self.sock.sendto(json.dumps(msg).encode(), (NODOS[destino], self.puerto))
            self.log("ENVIA", f"a PC{destino} V={self.V} '{texto}'")

    def _comparar(self):
        if len(self.recibidos) < 2:
            self.log("COMPARA", "se necesitan al menos 2 mensajes recibidos")
            return
        for i in range(len(self.recibidos)):
            for j in range(i + 1, len(self.recibidos)):
                (oa, va), (ob, vb) = self.recibidos[i], self.recibidos[j]
                self.log("COMPARA", f"A=PC{oa}{va}  B=PC{ob}{vb}  =>  {self.relacion(va, vb)}")

    def ejecutar(self):
        threading.Thread(target=self._escuchar, daemon=True).start()
        self.log("INICIO", f"Vectores UDP {self.puerto}, posiciones PC{self.orden}, V={self.V}")
        print("Comandos: local | enviar <id> <texto> | comparar | vector | salir")
        while True:
            partes = input("> ").split(maxsplit=2)
            if not partes:
                continue
            cmd = partes[0]
            if cmd == "local":
                self._local()
            elif cmd == "enviar" and len(partes) >= 2:
                self._enviar(int(partes[1]), partes[2] if len(partes) > 2 else "hola")
            elif cmd == "comparar":
                self._comparar()
            elif cmd == "vector":
                self.log("VECTOR", str(self.V))
            elif cmd == "salir":
                break


# ------------------------------ Factory ------------------------------
class FabricaAlgoritmos:
    _registro = {c.nombre: c for c in (Cristian, Berkeley, Lamport, Vectores)}

    @classmethod
    def crear(cls, nombre: str, nodo_id: int, rol: str, pub: Publicador) -> Algoritmo:
        if nombre not in cls._registro:
            raise ValueError(f"Algoritmo desconocido: {nombre}")
        return cls._registro[nombre](nodo_id, rol, pub)


def main():
    p = argparse.ArgumentParser(description="APE 8 - Sincronización de relojes")
    p.add_argument("algoritmo", choices=list(PUERTOS))
    p.add_argument("--id", type=int, required=True, choices=sorted(NODOS))
    p.add_argument("--rol", default="nodo",
                   help="servidor|cliente (Cristian), coordinador|esclavo (Berkeley)")
    a = p.parse_args()
    pub = Publicador()
    pub.suscribir(ConsolaObserver())
    (BASE / "logs").mkdir(exist_ok=True)
    pub.suscribir(ArchivoObserver(BASE / "logs" / f"{a.algoritmo}_PC{a.id}.log"))
    try:
        FabricaAlgoritmos.crear(a.algoritmo, a.id, a.rol, pub).ejecutar()
    except KeyboardInterrupt:
        print("\nFinalizado.")


if __name__ == "__main__":
    main()