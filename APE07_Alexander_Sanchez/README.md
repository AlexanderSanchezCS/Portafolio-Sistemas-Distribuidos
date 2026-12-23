<div align="center">

# Análisis Comparativo de Algoritmos de Sincronización

### APE 7 · Investigación sobre exclusión mutua en sistemas concurrentes y distribuidos

![LaTeX](https://img.shields.io/badge/LaTeX-XeLaTeX-008080?style=for-the-badge&logo=latex&logoColor=white)
![Overleaf](https://img.shields.io/badge/Overleaf-Reporte-47A141?style=for-the-badge&logo=overleaf&logoColor=white)
![Tipo](https://img.shields.io/badge/Tipo-Investigación-6E40C9?style=for-the-badge)

**Universidad Nacional de Loja** · Carrera de Computación · Sistemas Distribuidos · 6.º ciclo

**Docente:** Ing. José Guamán  **Autor:** Alexander Sánchez

</div>

---

## Contenido

- [Descripción](#descripción)
- [Contenido de la carpeta](#contenido-de-la-carpeta)
- [Temas del informe](#temas-del-informe)
- [Algoritmos analizados](#algoritmos-analizados)
- [Exclusión mutua distribuida](#exclusión-mutua-distribuida)
- [Mecanismo recomendado por escenario](#mecanismo-recomendado-por-escenario)
- [Compilar el informe](#compilar-el-informe)

---

## Descripción

Práctica de **investigación teórica** (sin código ejecutable). El informe analiza los principales algoritmos de sincronización usados en sistemas concurrentes y distribuidos: cómo funcionan, qué propiedades garantizan, cuánto cuestan y en qué escenario conviene cada uno.

Está organizado en las tres partes que pide la guía:

| Parte | Contenido |
|:--|:--|
| **1. Investigación teórica** | Condición de carrera, conceptos, requisitos de una solución, Peterson, Dekker, instrucciones atómicas, semáforos, mutex, monitores, spinlocks, Lamport y Ricart-Agrawala |
| **2. Análisis comparativo** | Tabla comparativa con los criterios de la guía y tabla de propiedades formales |
| **3. Interpretación** | Mecanismo más eficiente en sistemas multinúcleo, distribuidos y de tiempo real |

---

## Contenido de la carpeta

```
APE07_Alexander_Sanchez/
├── APE7_Alexander_Sanchez.pdf     # Informe final (Reporte Técnico)
├── README.md
└── latex/                         # Fuente del informe
    ├── main.tex
    ├── logo_unl.png
    └── fonts/                     # Montserrat (licencia OFL)
```

📄 **[Abrir el informe en PDF](APE7_Alexander_Sanchez.pdf)**

---

## Temas del informe

- **Condición de carrera** ilustrada con una tienda en línea que vende dos veces la última unidad en stock, con la traza paso a paso.
- **Requisitos** de una solución correcta: exclusión mutua, progreso y espera limitada.
- **Peterson y Dekker**, con el código, una traza de llegada simultánea y su comparación.
- **Soporte del hardware**: test-and-set, compare-and-swap y fetch-and-add.
- **Primitivas** del sistema operativo y su equivalente en C (POSIX Threads), Java y Python.
- **Espera activa frente a espera bloqueante**.
- **Algoritmos distribuidos**: Lamport, Ricart-Agrawala, Suzuki-Kasami y Maekawa.
- **10 preguntas de control** respondidas, conclusiones y recomendaciones.

El informe incluye 16 tablas y 2 figuras de elaboración propia.

---

## Algoritmos analizados

| Algoritmo | Procesos | Tipo de espera | Se apoya en | Uso típico |
|:--|:--:|:--|:--|:--|
| Peterson | 2 | Activa | Memoria compartida | Docencia |
| Dekker | 2 | Activa | Memoria compartida | Referencia histórica |
| Panadería (Lamport) | N | Activa | Memoria compartida | Base teórica para N procesos |
| Semáforo | N | Bloqueante | Sistema operativo | Productor-consumidor |
| Mutex | N | Bloqueante | Sistema operativo | Aplicaciones multihilo |
| Monitor | N | Bloqueante | Lenguaje | Clases con estado compartido |
| Spinlock | N | Activa | Instrucción atómica | Núcleo del sistema operativo |
| Lamport distribuido | N nodos | Por mensajes | Relojes lógicos | Orden de eventos distribuidos |
| Ricart-Agrawala | N nodos | Por mensajes | Relojes lógicos | Recursos compartidos en grupos pequeños |

---

## Exclusión mutua distribuida

```mermaid
sequenceDiagram
    participant P1
    participant P2
    participant P3
    Note over P2: t = 1
    P2->>P1: REQUEST (1, P2)
    P2->>P3: REQUEST (1, P2)
    P1-->>P2: REPLY
    P3-->>P2: REPLY
    Note over P2: Sección crítica
    P2->>P1: RELEASE
    P2->>P3: RELEASE
```

En el algoritmo de Lamport cada entrada cuesta **3(N − 1)** mensajes. Ricart-Agrawala elimina el `RELEASE` y baja a **2(N − 1)**.

| Algoritmo | Mensajes por entrada | Con 10 nodos | Punto débil |
|:--|:--:|:--:|:--|
| Centralizado | 3 | 3 | El coordinador es un punto único de falla |
| Lamport | 3(N − 1) | 27 | Necesita respuesta de todos los nodos |
| Ricart-Agrawala | 2(N − 1) | 18 | Necesita respuesta de todos los nodos |
| Suzuki-Kasami | 0 o N | 10 | La pérdida del token detiene el sistema |
| Maekawa | 3√N a 5√N | ≈ 9 a 16 | Puede producir deadlock |

---

## Mecanismo recomendado por escenario

| Escenario | Recomendado | Motivo |
|:--|:--|:--|
| Multinúcleo, aplicación general | Mutex adaptativo | No consume CPU en esperas largas |
| Kernel con secciones muy cortas | Spinlock con cola | Evita el cambio de contexto |
| Productor-consumidor | Semáforos o monitor | Cuentan recursos y permiten avisar entre hilos |
| Distribuido, pocos nodos | Ricart-Agrawala | Sin coordinador y con menos mensajes que Lamport |
| Distribuido, muchos nodos | Suzuki-Kasami o Maekawa | Menos mensajes por entrada |
| Tiempo real | Mutex con herencia de prioridad | Evita la inversión de prioridades |

---

## Compilar el informe

1. En Overleaf, crear un proyecto nuevo con **Upload Project** y subir el contenido de `latex/` comprimido en un zip.
2. Cambiar el compilador a **XeLaTeX** (*Menu → Compiler*).
3. Compilar `main.tex`.

En local, desde la carpeta `latex/`:

```bash
xelatex main.tex
xelatex main.tex
```

---

<div align="center">

Universidad Nacional de Loja · 2026

</div>
