<div align="center">

#  Algoritmos de Exclusión Mutua Distribuida

### APE 9 · Servidor Centralizado, Ricart y Agrawala y Anillo de Token

![Python](https://img.shields.io/badge/Python-3.x-3776AB?style=for-the-badge&logo=python&logoColor=white)
![Multiprocessing](https://img.shields.io/badge/IPC-multiprocessing.Queue-4B8BBE?style=for-the-badge&logo=python&logoColor=white)
![Linux](https://img.shields.io/badge/Linux-CachyOS-1793D1?style=for-the-badge&logo=linux&logoColor=white)

**Universidad Nacional de Loja** · Carrera de Computación · Sistemas Distribuidos · 6.º ciclo

**Docente:** Ing. José Guamán  **Autor:** Alexander Sánchez

</div>

---

##  Contenido

- [Descripción](#descripción)
- [Algoritmos implementados](#algoritmos-implementados)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Ejecución](#ejecución)
- [Salida esperada](#salida-esperada)
- [Experimento de inanición](#experimento-de-inanición)
- [Tabla de observaciones](#tabla-de-observaciones)
- [Conclusiones](#conclusiones)

---

##  Descripción

Esta práctica ejecuta, analiza y modifica tres algoritmos clásicos de **exclusión mutua distribuida**. Cada nodo es un proceso independiente (`multiprocessing.Process`) y los canales de comunicación se simulan con colas (`multiprocessing.Queue`). Los retrasos de red se simulan con `time.sleep` aleatorios.

En todas las pruebas se usan **3 nodos** (0, 1 y 2) y cada nodo intenta entrar **dos veces** a la sección crítica (SC).

---

##  Algoritmos implementados

### 1. Servidor Centralizado

```mermaid
sequenceDiagram
    participant N as Nodo
    participant S as Servidor
    N->>S: REQUEST
    S-->>N: GRANT
    Note over N: Sección crítica
    N->>S: RELEASE
```

Un servidor coordinador recibe las solicitudes en una cola y entrega el permiso (`GRANT`) a un solo nodo a la vez. Los demás quedan bloqueados en `grant_q.get()` hasta que el nodo activo envía `RELEASE`.

### 2. Ricart y Agrawala

```mermaid
sequenceDiagram
    participant N0 as Nodo 0
    participant N1 as Nodo 1
    participant N2 as Nodo 2
    N0->>N1: REQUEST (t=1)
    N0->>N2: REQUEST (t=1)
    N1-->>N0: REPLY
    N2-->>N0: REPLY
    Note over N0: Sección crítica
```

No hay coordinador. El nodo que quiere entrar envía `REQUEST` con su marca de tiempo de Lamport a los demás y espera **N − 1 `REPLY`**. Si otro nodo tiene una solicitud más antigua, difiere su respuesta; los empates se resuelven por ID.

### 3. Anillo de Token

```mermaid
flowchart LR
    N0((Nodo 0)) -- TOKEN --> N1((Nodo 1))
    N1 -- TOKEN --> N2((Nodo 2))
    N2 -- TOKEN --> N0
```

Un único `TOKEN` recorre el anillo `0 → 1 → 2 → 0`. Solo el nodo que tiene el token puede entrar a la SC y, al terminar su turno, lo pasa al siguiente.

---

##  Estructura del proyecto

```text
APE09_Alexander_Sanchez/
├── lab_mutual_exclusion/
│   └── algoritmos_exclusion.py   # Los tres algoritmos y el menú principal
├── README.md
└── APE9_Alexander_Sánchez.pdf    # Reporte técnico de la práctica
```

---

##  Ejecución

Requisito: Python 3.8 o superior (solo librerías estándar: `multiprocessing`, `queue`, `time`, `random`).

```bash
cd APE09_Alexander_Sanchez/lab_mutual_exclusion
python3 -m py_compile algoritmos_exclusion.py   # validar la sintaxis
python3 algoritmos_exclusion.py
```

El programa muestra un menú:

```text
--- Práctica de Exclusión Mutua Distribuida ---
1. Servidor Centralizado
2. Ricart y Agrawala
3. Anillo de Token
Seleccione el algoritmo a ejecutar (1-3):
```

---

##  Salida esperada

**Servidor Centralizado:** el servidor atiende las solicitudes en orden de llegada.

```text
[Centralizado] Nodo 1 solicitando SC...
[Centralizado] Servidor: Otorgando SC a Nodo 1
[Centralizado] NODO 1 ENTRANDO a la Sección Crítica...
[Centralizado] Nodo 2 solicitando SC...
[Centralizado] NODO 1 SALIENDO de la Sección Crítica.
[Centralizado] Servidor: Nodo 1 liberó la SC.
[Centralizado] Servidor: Otorgando SC a Nodo 2
```

**Ricart y Agrawala:** con el mismo tiempo lógico, el empate se resuelve por ID.

```text
[R&A] Nodo 1 solicita SC (Tiempo lógico: 1)
[R&A] Nodo 2 solicita SC (Tiempo lógico: 1)
[R&A] Nodo 0 solicita SC (Tiempo lógico: 1)
[Ricart-Agrawala] NODO 0 ENTRANDO a la Sección Crítica...
[Ricart-Agrawala] NODO 0 SALIENDO de la Sección Crítica.
[Ricart-Agrawala] NODO 1 ENTRANDO a la Sección Crítica...
```

**Anillo de Token:** el token circula en orden y solo su dueño entra a la SC.

```text
[Anillo] NODO 0 ENTRANDO a la Sección Crítica...
[Anillo] NODO 0 SALIENDO de la Sección Crítica.
[Anillo] Nodo 0 pasa Token a Nodo 1
[Anillo] NODO 1 ENTRANDO a la Sección Crítica...
```

---

##  Experimento de inanición

En `token_ring_node` se hicieron dos cambios para que el nodo 0 pidiera la SC en todos sus turnos:

```python
for _ in range(5):                      # antes: range(2)
    ...
    want_cs = (node_id == 0) or random.choice([True, False])
    if want_cs:
        execute_critical_section(node_id, "Anillo")
```

Los cambios se verificaron con:

```bash
grep -n -E 'for _ in range|want_cs' algoritmos_exclusion.py
```

**Resultado:** el nodo 0 entró en cada turno, pero los nodos 1 y 2 también accedieron a la SC, porque el nodo que tiene el token debe pasarlo al terminar. **No se observó inanición** mientras el token siguió circulando.

---

##  Tabla de observaciones

| Algoritmo | Manejo de retrasos (`sleep`) | Mensajes para entrar a la SC | ¿Inanición? | Punto único de falla |
|:--|:--|:--:|:--|:--|
| Servidor Centralizado | Espera aleatoria y bloqueo hasta recibir `GRANT` | 3 (`REQUEST`, `GRANT`, `RELEASE`) | No, orden de llegada | Sí: el servidor |
| Ricart y Agrawala | Espera N − 1 `REPLY`; las respuestas se difieren según prioridad | 2(N − 1) = 4 con 3 nodos | No, orden por reloj lógico e ID | Sin coordinador, pero cualquier nodo caído bloquea a los demás |
| Anillo de Token | Espera el `TOKEN` en su cola | Variable: 0 a N − 1 pasos del token | No, ni con el nodo 0 pidiendo siempre | Sí: la pérdida del token |

---

##  Conclusiones

1. Los tres algoritmos garantizaron la exclusión mutua: nunca hubo dos nodos dentro de la SC al mismo tiempo. El Servidor Centralizado lo logra con un coordinador, Ricart y Agrawala con marcas de tiempo de Lamport y el Anillo de Token con la posesión de un único token.
2. La elección depende del costo de mensajes y de la tolerancia a fallos: el Centralizado usa solo 3 mensajes pero depende del servidor; Ricart y Agrawala no tiene coordinador pero necesita 2(N − 1) mensajes; el Anillo de Token reparte el acceso sin inanición, pero se bloquea si el token se pierde.

---

<div align="center">

Universidad Nacional de Loja · 2026

</div>
