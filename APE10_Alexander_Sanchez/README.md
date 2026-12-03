<div align="center">

#  Algoritmo de Elección de Coordinador (Bully)

### APE 10 · Elección dinámica de líder en un sistema distribuido

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Contenedor-2496ED?style=for-the-badge&logo=docker&logoColor=white)

**Universidad Nacional de Loja** · Carrera de Computación · Sistemas Distribuidos · 6.º ciclo

**Docente:** Ing. José Guamán  **Autor:** Alexander Sánchez

</div>

---

##  Contenido

- [Descripción](#descripción)
- [Funcionamiento del algoritmo](#funcionamiento-del-algoritmo)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Diseño del código](#diseño-del-código)
- [Ejecución](#ejecución)
- [Salida esperada](#salida-esperada)
- [Resultados](#resultados)
- [Conclusiones](#conclusiones)

---

##  Descripción

Esta práctica simula el **Algoritmo Bully** para elegir un nuevo coordinador cuando el actual falla. Cada proceso es un objeto con un ID único, un estado (activo o inactivo) y un método para enviar mensajes.

El escenario de la guía es el siguiente:

1. Se crean los procesos **P1 a P5** y **P5** queda como coordinador inicial.
2. **P5** se desactiva para simular su caída.
3. **P2** detecta la falla e inicia la elección.
4. Los procesos activos con ID mayor responden **OK**.
5. El proceso activo de mayor ID repite la elección, nadie le responde y se anuncia con **COORDINATOR**.

El número de procesos se puede cambiar por argumento para comparar el costo de comunicación con 3, 5 y 7 procesos.

---

##  Funcionamiento del algoritmo

```mermaid
sequenceDiagram
    participant P1
    participant P2
    participant P3
    participant P4
    participant P5 as P5 (caído)

    Note over P5: Coordinador inactivo
    P2->>P3: ELECTION
    P3-->>P2: OK
    P2->>P4: ELECTION
    P4-->>P2: OK
    P2-xP5: ELECTION (sin respuesta)
    Note over P4: Nueva elección
    P4-xP5: ELECTION (sin respuesta)
    P4->>P1: COORDINATOR
    P4->>P2: COORDINATOR
    P4->>P3: COORDINATOR
    Note over P4: Nuevo coordinador
```

| Mensaje | Quién lo envía | Para qué |
|:--|:--|:--|
| `ELECTION` | El proceso que inicia la elección | Pregunta a los procesos con ID mayor si siguen activos |
| `OK` | Un proceso activo con ID mayor | Indica que toma el control de la elección |
| `COORDINATOR` | El ganador | Anuncia a los procesos activos quién es el nuevo coordinador |

---

##  Estructura del proyecto

```text
APE10_Alexander_Sanchez/
├── Practica_Bully/
│   ├── Main.java      # Clase Proceso + simulación de la elección
│   └── Dockerfile     # Imagen practica-bully para ejecutar la simulación
├── README.md
└── APE10_Alexander_Sánchez.pdf   # Informe de la práctica
```

---

##  Diseño del código

Todo el programa está en `Practica_Bully/Main.java`:

| Elemento | Responsabilidad |
|:--|:--|
| `Proceso` | Guarda el ID, el estado activo/inactivo y si es coordinador |
| `desactivar()` | Simula la caída del proceso |
| `establecerCoordinador()` | Marca o desmarca al proceso como coordinador |
| `enviarMensaje()` | Imprime el mensaje (`TIPO: Px -> Py`) y suma 1 al contador total |
| `Main` | Crea los procesos, provoca la falla, ejecuta la elección y muestra los resultados |

El tiempo se mide con `System.nanoTime()` desde la creación de los procesos hasta el anuncio del coordinador.

---

##  Ejecución

### Con Java

Requisito: JDK 17 o superior.

```bash
cd APE10_Alexander_Sanchez/Practica_Bully
javac Main.java
java Main        # 5 procesos (valor por defecto)
java Main 7      # número de procesos personalizado
```

### Con Docker

```bash
cd APE10_Alexander_Sanchez/Practica_Bully
docker build -t practica-bully .
docker run --rm practica-bully      # 5 procesos
docker run --rm practica-bully 3    # 3 procesos
docker run --rm practica-bully 7    # 7 procesos
```

El `Dockerfile` usa `eclipse-temurin:17-jdk`, compila `Main.java` dentro de la imagen y ejecuta `java Main`. El argumento de `docker run` llega al programa como número de procesos.

---

##  Salida esperada

Con 5 procesos:

```text
===== INICIO DE ELECCION =====
P2 inicia el proceso de elección.
ELECTION: P2 -> P3
OK: P3 -> P2
ELECTION: P2 -> P4
OK: P4 -> P2
ELECTION: P2 -> P5
P5 no responde (INACTIVO).

===== NUEVA ELECCION =====
ELECTION: P4 -> P5
P5 no responde (INACTIVO).

===== ANUNCIO DEL COORDINADOR =====
COORDINATOR: P4 -> P1
COORDINATOR: P4 -> P2
COORDINATOR: P4 -> P3

Nuevo coordinador: P4
Total de mensajes: 9
```

---

##  Resultados

| Procesos | Proceso caído | Nuevo coordinador | ELECTION | OK | COORDINATOR | Total | Tiempo (ms) |
|:--:|:--:|:--:|:--:|:--:|:--:|:--:|:--:|
| 3 | P3 | P2 | 1 | 0 | 1 | **2** | 23,86 |
| 5 | P5 | P4 | 4 | 2 | 3 | **9** | 24,12 |
| 7 | P7 | P6 | 6 | 4 | 5 | **15** | 23,92 |

- En todas las pruebas el nuevo coordinador fue el **proceso activo con mayor ID**.
- Con n ≥ 4 procesos, esta implementación genera **3n − 6 mensajes**.
- El tiempo casi no cambia porque todos los procesos corren en el mismo programa, sin red ni timeouts reales.

> En esta simulación solo el proceso activo de mayor ID repite la elección. En el Algoritmo Bully completo cada proceso que responde OK inicia su propia elección, y el número de mensajes puede crecer hasta **O(n²)** en el peor caso.

---

##  Conclusiones

1. El Algoritmo Bully eligió correctamente a P4 como nuevo coordinador después de la falla de P5. Con 3, 5 y 7 procesos el resultado fue el mismo: ganó el proceso activo de mayor ID y los demás lo reconocieron con el mensaje COORDINATOR.
2. El costo de comunicación aumenta con el número de procesos (2, 9 y 15 mensajes). El algoritmo funciona bien con pocos nodos, pero en sistemas grandes el número de mensajes puede llegar a O(n²).

---

<div align="center">

Universidad Nacional de Loja · 2026

</div>
