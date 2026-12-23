<div align="center">

# De los Sensores a las Colas

### APE 5 · Telemetría vehicular con MQTT, SQLite y RabbitMQ

![Python](https://img.shields.io/badge/Python-3.8+-3776AB?style=for-the-badge&logo=python&logoColor=white)
![Mosquitto](https://img.shields.io/badge/Mosquitto-MQTT-3C5280?style=for-the-badge&logo=eclipsemosquitto&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-AMQP-FF6600?style=for-the-badge&logo=rabbitmq&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-Persistencia-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)

**Universidad Nacional de Loja** · Carrera de Computación · Sistemas Distribuidos · 6.º ciclo

**Docente:** Ing. José Guamán  **Autor:** Alexander Sánchez

</div>

---

## Contenido

- [Descripción](#descripción)
- [Arquitectura](#arquitectura)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Componentes](#componentes)
- [Ejecución](#ejecución)
- [Verificación](#verificación)
- [Detener los servicios](#detener-los-servicios)

---

## Descripción

Sensores simulados de tres vehículos (`VH-001`, `VH-002`, `VH-003`) publican GPS, temperatura y nivel de combustible por **MQTT**. Un suscriptor guarda todas las lecturas en **SQLite** y un puente las distribuye en colas de **RabbitMQ**:

| Condición | Mensaje | Cola de RabbitMQ |
|:--|:--|:--|
| Toda lectura GPS | Telemetría | `cola.gps.telemetria` |
| Temperatura mayor a 4 °C | `TEMP_ALERT` | `cola.alertas.temperatura` |
| Combustible menor al 20 % | `FUEL_LOW` | `cola.combustible.nivel` |

📄 **[Informe del APE 5 (PDF)](APE5_Alexander_S%C3%A1nchez.pdf)**

Esta práctica es la base de la [APE 6](../APE06_Alexander_Sanchez), que agrega un microservicio Spring Boot que consume las colas.

---

## Arquitectura

```mermaid
flowchart LR
    SIM["simulador_sensores.py<br/>3 vehículos"] -- "MQTT<br/>flota/{id}/{sensor}" --> MQ[("Mosquitto<br/>:1883")]
    PA["prueba_alertas.py"] -- MQTT --> MQ
    MQ --> SUB["suscriptor_sqlite.py"]
    MQ --> BR["mqtt_rabbitmq_bridge.py"]
    SUB --> DB[("telemetria.db<br/>SQLite")]
    BR -- "GPS" --> Q0["cola.gps.telemetria"]
    BR -- "temp > 4 °C" --> Q1["cola.alertas.temperatura"]
    BR -- "fuel < 20 %" --> Q2["cola.combustible.nivel"]
    subgraph RMQ["RabbitMQ :5672 · panel :15672"]
        Q0
        Q1
        Q2
    end
```

---

## Estructura del proyecto

```
APE05_Alexander_Sanchez/
├── APE5_Alexander_Sánchez.pdf
├── README.md
└── PracticasDistribuidos-Mensajeria/mqtt-flota/
    ├── docker-compose.yml          # Mosquitto + RabbitMQ
    ├── mosquitto/config/mosquitto.conf
    ├── requirements.txt            # paho-mqtt, pika
    ├── simulador_sensores.py
    ├── suscriptor_sqlite.py
    ├── mqtt_rabbitmq_bridge.py
    ├── prueba_alertas.py
    ├── verificar_resultados.py
    └── telemetria.db               # Base generada en las pruebas
```

---

## Componentes

| Script | Función |
|:--|:--|
| `simulador_sensores.py` | Publica lecturas aleatorias de GPS, temperatura y combustible de los 3 vehículos |
| `suscriptor_sqlite.py` | Se suscribe a todos los tópicos y guarda cada lectura en `gps_data`, `temp_data` o `fuel_data` |
| `mqtt_rabbitmq_bridge.py` | Reenvía el GPS a su cola, evalúa los umbrales y publica las alertas en RabbitMQ |
| `prueba_alertas.py` | Publica valores controlados que deben disparar las dos alertas |
| `verificar_resultados.py` | Muestra cuántos registros hay en cada tabla y las últimas lecturas |

---

## Ejecución

Requisitos: Python 3.8 o superior y Docker con Compose v2.

### 1. Preparar el entorno

```bash
git clone https://github.com/AlexanderSanchezCS/Portafolio-Sistemas-Distribuidos.git
cd Portafolio-Sistemas-Distribuidos/APE05_Alexander_Sanchez/PracticasDistribuidos-Mensajeria/mqtt-flota

python3 -m venv .venv
source .venv/bin/activate        # Windows: .venv\Scripts\activate
pip install -r requirements.txt

docker compose up -d
docker compose ps                # mosquitto_broker y rabbitmq_broker en Up
```

### 2. Ejecutar los componentes

Cada uno en su propia terminal, dentro de `mqtt-flota/` y con el entorno virtual activado, en este orden:

```bash
python -u suscriptor_sqlite.py       # Terminal 1
python -u mqtt_rabbitmq_bridge.py    # Terminal 2
python -u simulador_sensores.py      # Terminal 3
```

Con el sistema en marcha, en una cuarta terminal:

```bash
python -u prueba_alertas.py          # fuerza una alerta de temperatura y otra de combustible
```

---

## Verificación

**SQLite:**

```bash
python -u verificar_resultados.py
```

Muestra el número de registros de `gps_data`, `temp_data` y `fuel_data`, y las últimas lecturas de temperatura.

**RabbitMQ:** abrir **http://localhost:15672** (usuario `guest`, contraseña `guest`) y, en la pestaña **Queues**, comprobar que `cola.gps.telemetria`, `cola.alertas.temperatura` y `cola.combustible.nivel` reciben mensajes.

---

## Detener los servicios

`Ctrl + C` en cada terminal y luego:

```bash
docker compose down
```

---

<div align="center">

Universidad Nacional de Loja · 2026

</div>
