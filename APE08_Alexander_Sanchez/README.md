<div align="center">

# Sincronización de Relojes en Sistemas Distribuidos

### APE 8 · Algoritmos de Cristian, Berkeley, Lamport y Vectores de Tiempo

![Python](https://img.shields.io/badge/Python-3.12-3776AB?style=for-the-badge&logo=python&logoColor=white)
![Linux](https://img.shields.io/badge/Linux-Ubuntu%20Server-E95420?style=for-the-badge&logo=ubuntu&logoColor=white)
![VirtualBox](https://img.shields.io/badge/VirtualBox-3%20nodos-183A61?style=for-the-badge&logo=virtualbox&logoColor=white)
![Wireshark](https://img.shields.io/badge/Wireshark-análisis-1679A7?style=for-the-badge&logo=wireshark&logoColor=white)

**Universidad Nacional de Loja** · Carrera de Computación · Sistemas Distribuidos · 6.º ciclo

**Docente:** Ing. José Guamán **Autor:** Alexander Sánchez

</div>

---

## Contenido

- [Descripción](#descripción)
- [Algoritmos implementados](#algoritmos-implementados)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Diseño del código](#diseño-del-código)
- [Requisitos y preparación del laboratorio](#requisitos-y-preparación-del-laboratorio)
- [Ejecución](#ejecución)
- [Salida esperada](#salida-esperada)
- [Resultados](#resultados)
- [Conclusiones](#conclusiones)
- [Video y documentación](#video-y-documentación)

---

## Descripción

Esta práctica implementa cuatro algoritmos de sincronización de relojes en una red de **tres nodos Linux**. Dos son algoritmos **físicos**, que ajustan la hora real del sistema, y dos son algoritmos **lógicos**, que ordenan los eventos sin depender de la hora. El tráfico de cada algoritmo se analiza con **Wireshark**.

Por indicación del docente, la red de cinco computadoras de la guía se reemplazó por un laboratorio virtual de tres máquinas:

| Nodo | Equipo | IP | Rol |
|---|---|---|---|
| **PC1** | Máquina anfitriona (CachyOS) | `192.168.56.1` | Servidor de tiempo / Coordinador |
| **PC2** | VM Ubuntu Server (solo terminal) | `192.168.56.11` | Cliente / Esclavo |
| **PC3** | VM Ubuntu Server (solo terminal) | `192.168.56.12` | Cliente / Esclavo |

> La sincronización automática por NTP se desactiva en los tres nodos para que la hora **solo cambie por acción de los algoritmos**.

---

## Algoritmos implementados

| Algoritmo | Tipo | Transporte | Idea principal |
|---|---|---|---|
| **Cristian** | Físico, cliente-servidor | UDP `5001` | El cliente pide la hora, mide `RTT = t3 − t1` y ajusta su reloj a `t2 + RTT/2`. |
| **Berkeley** | Físico, coordinador-esclavos | TCP `5002` | El coordinador recoge la hora de todos, compensa el RTT, calcula el **promedio** y envía a cada nodo cuánto debe ajustar. |
| **Lamport** | Lógico | UDP `5003` | Un contador por nodo. Al enviar aumenta en 1 y al recibir aplica `L = max(L_local, L_recibido) + 1`. |
| **Vectores de tiempo** | Lógico | UDP `5004` | Un vector de 3 posiciones por nodo. Permite distinguir eventos **causales** (`A → B`) de **concurrentes** (`A ‖ B`). |

---

## Estructura del proyecto

```
APE08_Alexander_Sanchez/
├── relojes.py                  # Programa único con los 4 algoritmos
├── nodos.json                  # IPs de los nodos y coordinador
├── logs/                       # Logs generados por cada algoritmo y nodo
│   ├── cristian_PC1.log ...
│   ├── pc2/                    # Logs copiados desde PC2
│   └── pc3/                    # Logs copiados desde PC3
├── capturas/                   # Capturas de Wireshark
│   ├── cristian.pcapng
│   ├── berkeley.pcapng
│   ├── lamport.pcapng
│   ├── vectores.pcapng
│   └── latencia.pcapng
├── APE8_Alexander_Sanchez.pdf  # Informe técnico
└── README.md
```

---

## Diseño del código

`relojes.py` aplica cuatro patrones de diseño:

| Patrón | Clase | Uso |
|---|---|---|
| **Strategy** | `Algoritmo` → `Cristian`, `Berkeley`, `Lamport`, `Vectores` | Cada algoritmo es una estrategia intercambiable con su propio método `ejecutar()`. |
| **Factory** | `FabricaAlgoritmos` | Crea el algoritmo indicado por línea de comandos. |
| **Observer** | `Publicador`, `ConsolaObserver`, `ArchivoObserver` | Cada evento se muestra en consola y se guarda en `logs/<algoritmo>_PC<id>.log`. |
| **Singleton** | `RelojSistema` | Único punto que lee y modifica la hora del sistema (`date -s`). |

Formato de cada línea de log:

```
[HH:MM:SS.mmm] PCn | EVENTO       | detalle
```

---

## Requisitos y preparación del laboratorio

### Requisitos

- **Linux** en los tres nodos. No funciona en Windows por el cortafuegos y por el comando `date`.
- **Python 3.10 o superior**. Solo usa la librería estándar, así que no hay que instalar nada con `pip`.
- **VirtualBox** con dos VMs de Ubuntu Server: 2 GB de RAM, 2 CPU y 8 GB de disco cada una.
- **Wireshark** en PC1. Opcionalmente, `tcpdump` en las VMs.

### 1. Red entre los nodos

Cada VM tiene dos adaptadores:
- **Adaptador 1:** *Adaptador puente*, para tener Internet.
- **Adaptador 2:** *Solo anfitrión*, en `vboxnet0`, que es la red de la práctica.

En el anfitrión, crea la red solo anfitrión una sola vez:

```bash
VBoxManage hostonlyif create
VBoxManage hostonlyif ipconfig vboxnet0 --ip 192.168.56.1 --netmask 255.255.255.0
```

En cada VM, asigna la IP estática en `/etc/netplan/50-cloud-init.yaml`. Este es el ejemplo de PC2; en PC3 cambia la IP a `.12`:

```yaml
network:
  version: 2
  ethernets:
    enp0s8:
      dhcp4: false
      addresses: [192.168.56.11/24]
```

```bash
sudo chmod 600 /etc/netplan/50-cloud-init.yaml
sudo netplan apply
ping -c 3 192.168.56.1
```

### 2. Configurar `nodos.json`

Si las IPs son distintas, edita este archivo. Debe ser **el mismo** en los tres nodos:

```json
{"coordinador": 1, "nodos": {"1": "192.168.56.1", "2": "192.168.56.11", "3": "192.168.56.12"}}
```

### 3. Copiar el programa a las VMs

Desde la carpeta del proyecto en PC1:

```bash
scp relojes.py nodos.json alexander@192.168.56.11:~
scp relojes.py nodos.json alexander@192.168.56.12:~
```

### 4. Desactivar NTP y unificar la zona horaria (en los 3 nodos)

```bash
sudo timedatectl set-ntp false
sudo timedatectl set-timezone America/Guayaquil
```

Si el cortafuegos de PC1 está activo, permite el tráfico de la red de la práctica:

```bash
sudo ufw allow in on vboxnet0
```

### Cambiar la hora para las pruebas

Este formato funciona con cualquier idioma del sistema. Aquí se atrasa el reloj 5 minutos (300 s):

```bash
sudo date -s "@$(( $(date +%s) - 300 ))"
```

Para adelantarlo, usa `+` en lugar de `-`.

---

## Ejecución

Ayuda general del programa:

```bash
python3 relojes.py --help
```

> Los algoritmos **físicos** necesitan `sudo` porque cambian la hora del sistema. Los **lógicos** no lo necesitan.

### Cristian (UDP 5001)

```bash
# PC1: servidor de tiempo
python3 relojes.py cristian --id 1 --rol servidor

# PC2 y PC3: clientes (después de desincronizarlos)
sudo python3 relojes.py cristian --id 2 --rol cliente
sudo python3 relojes.py cristian --id 3 --rol cliente
```

### Berkeley (TCP 5002)

Inicia primero los esclavos y después el coordinador:

```bash
# PC2 y PC3: esclavos
sudo python3 relojes.py berkeley --id 2 --rol esclavo
sudo python3 relojes.py berkeley --id 3 --rol esclavo

# PC1: coordinador
sudo python3 relojes.py berkeley --id 1 --rol coordinador
```

### Lamport (UDP 5003)

Inicia los tres nodos. Luego presiona **ENTER** una vez en cada uno para enviar 3 mensajes, y termina con **Ctrl+C**.

```bash
python3 relojes.py lamport --id 1    # PC1
python3 relojes.py lamport --id 2    # PC2
python3 relojes.py lamport --id 3    # PC3
```

### Vectores de tiempo (UDP 5004)

```bash
python3 relojes.py vectores --id 1   # PC1
python3 relojes.py vectores --id 2   # PC2
python3 relojes.py vectores --id 3   # PC3
```

Comandos dentro del programa:

| Comando | Acción |
|---|---|
| `local` | Registra un evento interno. |
| `enviar <id> <texto>` | Envía un mensaje al nodo `<id>`, que es el **destino** y no el nodo propio. |
| `comparar` | Compara los vectores de los mensajes recibidos (necesita al menos 2). |
| `vector` | Muestra el vector actual. |
| `salir` | Termina el programa. |

Este escenario de prueba muestra concurrencia y causalidad:

```
PC1: local → enviar 2 hola → local → enviar 3 dato
PC3: local
PC2: enviar 3 reenvio
PC3: comparar          → A || B CONCURRENTES
PC1: enviar 2 causa
PC2: enviar 3 efecto
PC3: comparar          → A -> B (A ocurrió antes que B)
```

### Prueba de latencia (opcional)

Agrega a PC2 un retardo de 80 ms con un jitter de ±20 ms y repite Cristian 5 veces:

```bash
sudo tc qdisc add dev enp0s8 root netem delay 80ms 20ms
for i in 1 2 3 4 5; do sudo python3 relojes.py cristian --id 2 --rol cliente; sleep 2; done
sudo tc qdisc del dev enp0s8 root
```

### Al terminar

Restablece la hora real en los tres nodos:

```bash
sudo timedatectl set-ntp true
```

---

## Salida esperada

**Cristian, en PC2:**
```
[19:12:42.648] PC2 | RTT          | t3 - t1 = 0.669 ms
[19:12:42.648] PC2 | OFFSET       | corrección aplicada = +300.499 s
[19:17:43.151] PC2 | VERIFICACION | diferencia con el servidor tras el ajuste = -1.699 ms
```

**Berkeley, en el coordinador PC1:**
```
[19:42:55.886] PC1 | RESPUESTA    | PC2 hora=19:36:56.501 RTT=0.603 ms diferencia=-359.384 s
[19:42:55.888] PC1 | RESPUESTA    | PC3 hora=19:47:56.558 RTT=0.891 ms diferencia=+300.671 s
[19:42:55.888] PC1 | PROMEDIO     | diferencia promedio de 3 relojes = -19.571 s
```

**Lamport:**
```
[21:26:50.846] PC2 | RECIBE       | de PC3 L=9 'msg2 de PC3' | max(7,9)+1 = 10
```

**Vectores, en PC3:**
```
A=PC2[2, 2, 0]  B=PC1[4, 0, 0]  =>  A || B  CONCURRENTES
A=PC1[4, 0, 0]  B=PC2[5, 4, 0]  =>  A -> B (A ocurrió antes que B)
```

---

## Resultados

| Algoritmo | Resultado obtenido |
|---|---|
| **Cristian** | PC2 corrigió **+300,5 s** y PC3 **−176,3 s**. Ambos quedaron a menos de **2 ms** del servidor. |
| **Berkeley** | Los tres nodos convergieron al promedio de **−19,571 s**, con 1 a 2 ms de diferencia entre ellos. |
| **Lamport** | Relojes finales de **11, 10 y 10**. Siempre se cumplió que `L(envío) < L(recepción)`. |
| **Vectores** | Se detectó `[2,2,0] ‖ [4,0,0]` (concurrentes) y `[4,0,0] → [5,4,0]` (causal). |
| **Latencia** | Con 80 ± 20 ms, el RTT subió de **0,67 ms a 76–93 ms** y el error de verificación llegó a **±6 ms**. |

---

## Conclusiones

- Los algoritmos **físicos** sincronizan la hora real, pero su precisión depende directamente del **RTT** y de la **simetría** de la red. Cristian supone que la ida y la vuelta tardan lo mismo, y con retardo asimétrico pierde exactitud.
- **Berkeley** no necesita una fuente de hora correcta: lleva a todos los nodos al promedio del grupo.
- Los algoritmos **lógicos** ordenan los eventos sin depender de la hora. Los **vectores de tiempo** detectan además la concurrencia, cosa que el orden de llegada de los paquetes en Wireshark no permite.
- Una captura en un solo punto de la red no muestra todo el tráfico: los mensajes entre PC2 y PC3 solo se observaron con `tcpdump` dentro de PC3.

---

## Video y documentación

- 🎥 **Video de la práctica:** [Ver en Google Drive](https://drive.google.com/file/d/1XYblpOQ9diO9A_UwR3P3FLT2dKNfhNEd/view?usp=sharing)
- 📄 **Informe técnico:** [`APE8_Alexander_Sanchez.pdf`](./APE8_Alexander_Sanchez.pdf)

<div align="center">

Universidad Nacional de Loja · 2026

</div>
