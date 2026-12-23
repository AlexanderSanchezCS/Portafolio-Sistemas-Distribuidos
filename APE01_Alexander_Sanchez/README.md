<div align="center">

# Arquitecturas de Sistemas Distribuidos

### APE 1 · Análisis colaborativo de las arquitecturas principales

![Tipo](https://img.shields.io/badge/Tipo-Investigación-6E40C9?style=for-the-badge)
![draw.io](https://img.shields.io/badge/draw.io-Diagramas-F08705?style=for-the-badge&logo=diagramsdotnet&logoColor=white)
![Grupo](https://img.shields.io/badge/Trabajo-Grupal-2E7D32?style=for-the-badge)

**Universidad Nacional de Loja** · Carrera de Computación · Sistemas Distribuidos · 6.º ciclo

**Docente:** Ing. José Guamán  **Grupo 6:** Alexander Sánchez · Ariel Tandazo · Jossibel Pérez · Leonardo Sánchez

</div>

---

## Contenido

- [Descripción](#descripción)
- [Contenido de la carpeta](#contenido-de-la-carpeta)
- [Arquitecturas analizadas](#arquitecturas-analizadas)
- [Matriz comparativa](#matriz-comparativa)
- [Metodología](#metodología)

---

## Descripción

Práctica de **investigación grupal** (sin código ejecutable). El equipo analizó las cuatro arquitecturas fundamentales de los sistemas distribuidos: cliente-servidor, peer-to-peer, multicapa y microservicios. Para cada una se identificaron su estructura, ventajas, desventajas, escalabilidad y ejemplos reales, se elaboró su diagrama en draw.io y se completó una matriz comparativa con la información expuesta por todos los grupos. Por último, se eligió la arquitectura más adecuada para un caso de estudio (tanque anti-derrame).

---

## Contenido de la carpeta

| Archivo | Descripción |
|:--|:--|
| [`APE1_Alexander_Sánchez.pdf`](APE1_Alexander_Sánchez.pdf) | Informe del APE (Reporte Técnico): matriz por arquitectura, diagramas, matriz comparativa y caso de estudio |
| [`Presentacion_Arquitecturas_Sistemas_Distribuidos.pdf`](Presentacion_Arquitecturas_Sistemas_Distribuidos.pdf) | Diapositivas usadas en la socialización del grupo |

---

## Arquitecturas analizadas

```mermaid
flowchart LR
    subgraph CS["Cliente-servidor"]
        C1[Cliente] --> S[(Servidor)]
        C2[Cliente] --> S
    end
    subgraph P2P["Peer-to-peer"]
        N1((Nodo)) <--> N2((Nodo))
        N2 <--> N3((Nodo))
        N3 <--> N1
    end
    subgraph MC["Multicapa"]
        P[Presentación] --> L[Lógica] --> D[(Datos)]
    end
    subgraph MS["Microservicios"]
        G[API Gateway] --> A[Servicio A]
        G --> B[Servicio B]
        A --> DA[(BD A)]
        B --> DB[(BD B)]
    end
```

---

## Matriz comparativa

| Criterio | Cliente-servidor | Peer-to-peer | Multicapa | Microservicios |
|:--|:--|:--|:--|:--|
| **Estructura** | Clientes que solicitan y un servidor central que responde | Nodos iguales que actúan como cliente y servidor | Capas con responsabilidades separadas | Servicios pequeños e independientes, cada uno con su base de datos |
| **Ventajas** | Control y seguridad centralizados; mantenimiento simple | Sin punto único de falla; cada nodo aporta recursos | Modularidad; se modifica una capa sin afectar a las demás | Despliegue y escalado independientes por servicio |
| **Desventajas** | El servidor es un punto único de falla y un cuello de botella | Difícil de administrar y asegurar | Sobrecarga de comunicación entre capas | Más componentes, latencia de red y consistencia de datos |
| **Escalabilidad** | Vertical, u horizontal con balanceo | Alta: crece con cada nodo | Por capa, de forma independiente | Horizontal por servicio (p. ej., Kubernetes) |
| **Ejemplos** | Aplicaciones web, correo electrónico | BitTorrent, blockchain, IPFS | Sistemas bancarios y académicos | Netflix, SoundCloud |

---

## Metodología

| Fase | Actividad |
|:--|:--|
| 0 | Formación de equipos de 4 integrantes |
| 1 | Investigación de cada arquitectura y diagrama en draw.io |
| 2 | Socialización: exposición de cada equipo y llenado de la matriz comparativa |
| 3 | Caso de estudio: elección y justificación de la arquitectura, con su diagrama |
| 4 | Redacción del reporte y conclusiones individuales |

---

<div align="center">

Universidad Nacional de Loja · 2026

</div>
