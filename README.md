<div align="center">

# Portafolio de Sistemas Distribuidos

**Alexander Antonio Sánchez Azuero** · Ingeniería en Computación · Universidad Nacional de Loja

Sistemas Distribuidos · 6.º ciclo · Docente: Ing. José Guamán

![Python](https://img.shields.io/badge/Python-3776AB?style=flat-square&logo=python&logoColor=white)
![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-FF6600?style=flat-square&logo=rabbitmq&logoColor=white)
![MQTT](https://img.shields.io/badge/MQTT-3C5280?style=flat-square&logo=eclipsemosquitto&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)

</div>

---

## Actividades práctico-experimentales (APE)

| APE | Tema | Tecnologías |
|:--:|:--|:--|
| [**1**](APE01_Alexander_Sanchez) | Arquitecturas de sistemas distribuidos | Informe |
| [**2**](APE02_Alexander_Sanchez) | Cliente-servidor con archivos | Python · archivos de texto |
| [**3**](APE03_Alexander_Sanchez) | Sincronización de procesos: exclusión mutua, semáforos y problemas clásicos de concurrencia | Spring Boot · JavaScript · Docker |
| [**4**](APE04_Alexander_Sanchez) | Comunicación inter-proceso (IPC) y en red con agente de IA | Python · `multiprocessing` · TCP · Ollama |
| [**5**](APE05_Alexander_Sanchez) | De los sensores a las colas: MQTT + SQLite + RabbitMQ | Python · Mosquitto · SQLite · RabbitMQ |
| [**6**](APE06_Alexander_Sanchez) | Sistema integral de monitoreo de flota: IoT + microservicios | Python · Spring Boot · RabbitMQ · Docker |
| [**7**](APE07_Alexander_Sanchez) | Análisis comparativo de algoritmos de sincronización (investigación) | Informe · LaTeX |
| [**8**](APE08_Alexander_Sanchez) | Sincronización de relojes: Cristian, Berkeley, Lamport y vectores de tiempo | Python · VirtualBox · Wireshark |
| [**9**](APE09_Alexander_Sanchez) | Algoritmos de exclusión mutua distribuida: Servidor Centralizado, Ricart y Agrawala y Anillo de Token | Python · `multiprocessing` |
| [**10**](APE10_Alexander_Sanchez) | Algoritmo de elección de coordinador (Bully) | Java · Docker |
| [**11**](APE11_Alexander_Sanchez) | Tolerancia a fallas bizantinas (BFT): consenso con nodos bizantinos sobre el E-commerce Distribuido | Java · Spring Boot · React · JFreeChart |

Cada carpeta contiene el informe en PDF y, en las prácticas con código, el código fuente (o el enlace a su repositorio) y un `README.md` con las instrucciones de ejecución.

---

## Recorrido del curso

```mermaid
flowchart LR
    A1["APE 1<br/>Arquitecturas"] --> A2["APE 2<br/>Cliente-servidor"]
    A2 --> A3["APE 3<br/>Sincronización"]
    A3 --> A4["APE 4<br/>IPC + red + IA"]
    A4 --> A5["APE 5<br/>MQTT + RabbitMQ"]
    A5 --> A6["APE 6<br/>IoT + microservicios"]
    A6 --> A7["APE 7<br/>Algoritmos de sincronización"]
    A7 --> A8["APE 8<br/>Sincronización de relojes"]
    A8 --> A9["APE 9<br/>Exclusión mutua"]
    A9 --> A10["APE 10<br/>Elección Bully"]
    A10 --> A11["APE 11<br/>Fallas bizantinas"]
```

Las prácticas avanzan desde los conceptos de arquitectura hacia sistemas completos: primero la comunicación cliente-servidor, luego la coordinación entre hilos y procesos, la comunicación por red con un agente de IA, después la mensajería asíncrona con brokers, la integración de IoT con microservicios en contenedores, el análisis teórico de los algoritmos de sincronización, la sincronización de relojes entre nodos, los algoritmos de exclusión mutua distribuida, la elección de un coordinador cuando un proceso falla y, por último, el consenso tolerante a nodos bizantinos.

---

## Uso

```bash
git clone https://github.com/AlexanderSanchezCS/Portafolio-Sistemas-Distribuidos.git
cd Portafolio-Sistemas-Distribuidos
```

Luego se entra a la carpeta de la práctica y se siguen los pasos de su `README.md`.

---

<div align="center">

Universidad Nacional de Loja · 2026

</div>
