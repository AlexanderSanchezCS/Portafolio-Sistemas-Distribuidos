# APE 11 – Tolerancia a Fallas Bizantinas (BFT)

**Asignatura:** Sistemas Distribuidos – Universidad Nacional de Loja
**Estudiante:** Alexander Antonio Sánchez Azuero (6.º ciclo, paralelo A)
**Docente:** Ing. José O. Guamán Q.
**Código fuente:** [Comercio-Electr-nico-Distribuido, rama `feature/ape11-bft`](https://github.com/AlexanderSanchezCS/Comercio-Electr-nico-Distribuido/tree/feature/ape11-bft)

---

## Contenido de esta carpeta

| Archivo | Descripción |
|---|---|
| [`APE11_Alexander_Sánchez.pdf`](APE11_Alexander_S%C3%A1nchez.pdf) | Informe de la práctica |
| `README.md` | Este documento |

El código de la práctica vive en el repositorio del proyecto de unidad (enlace de arriba), porque `ms-consenso` es un microservicio del **E-commerce Distribuido** y se desarrolló dentro de ese proyecto. La sección 5 explica cómo descargarlo y ejecutarlo.

## 1. Descripción

La práctica se desarrolló sobre el proyecto de unidad **E-commerce Distribuido**. Al proyecto se le añadió el microservicio **`ms-consenso`**, que simula nodos validadores de órdenes de compra y decide por consenso si se **aprueba una transacción**, incluso cuando algunos nodos se comportan de forma bizantina.

El sistema permite:

- Elegir un **coordinador** con el **algoritmo Bully** y volver a elegirlo cuando el coordinador se cae.
- Hacer que cada nodo vote **SI / NO** sobre la decisión *Aprobar Transacción*.
- Simular **nodos bizantinos** que envían votos contradictorios: SI a los nodos pares y NO a los impares.
- Detectar **inconsistencias** y comprobar la condición **N ≥ 3f + 1**.
- Comparar 0, 1 y 2 nodos bizantinos y graficar el resultado con **JFreeChart**.
- Operar todo desde una **interfaz web** (página *Consenso BFT*) dentro del frontend del e-commerce.

## 2. Tecnologías

| Capa | Tecnología |
|---|---|
| Back-end | Java 21, Spring Boot 3.3.7, Maven, JFreeChart |
| Front-end | React 18, Vite, Node.js |
| Pruebas | curl, jq |

## 3. Estructura relevante

```
ecommerce-distribuido/
├── backend/
│   └── ms-consenso/          # Microservicio de consenso BFT (puerto 8086)
└── frontend/                 # React + Vite, página /consenso
```

## 4. Patrones de diseño

| Patrón | Dónde se aplica |
|---|---|
| **Strategy** | `ComportamientoNodo` con `ComportamientoHonesto` y `ComportamientoBizantino` (deciden qué voto se envía a cada nodo) |
| **Factory** | `NodoFactory` crea los nodos con su comportamiento |
| **Observer** | `RondaObserver`, con `LoggerRondaObserver` (log de rondas) y `ResultadosObserver` (estadísticas del experimento) |
| **Facade / Service** | Front-end: módulo `consensoApi` que concentra las llamadas REST |
| **Custom Hook** | Front-end: `useConsenso()` separa la lógica de la vista |

## 5. Ejecución

### Requisitos

- Java 21 y Maven
- Node.js 18 o superior
- `git`
- `jq` (opcional, para leer el JSON en terminal)

### 5.1 Descargar el código

El código está dentro de este portafolio, en la carpeta `ecommerce-distribuido/`:

```bash
git clone https://github.com/AlexanderSanchezCS/Portafolio-Sistemas-Distribuidos.git
cd Portafolio-Sistemas-Distribuidos/APE11_Alexander_Sanchez/ecommerce-distribuido
```

> También está en la rama `feature/ape11-bft` del fork [Comercio-Electr-nico-Distribuido](https://github.com/AlexanderSanchezCS/Comercio-Electr-nico-Distribuido/tree/feature/ape11-bft).

Los comandos siguientes se ejecutan desde la carpeta `ecommerce-distribuido/`, que contiene `backend/` y `frontend/`.

### 5.2 Back-end (`ms-consenso`)

```bash
cd backend/ms-consenso
mvn spring-boot:run
```

El servicio queda en `http://localhost:8086/api/consenso`. Para detenerlo, `Ctrl+C`.

### 5.3 Front-end

En otra terminal, desde la raíz del proyecto:

```bash
cd frontend
npm install
npm run dev
```

Abrir `http://localhost:5173/consenso`.

> El front-end lee la variable `VITE_CONSENSO_URL` (por defecto `http://localhost:8086/api/consenso`).

## 6. Endpoints REST

Base: `http://localhost:8086/api/consenso`

| Método | Ruta | Cuerpo (JSON) | Descripción |
|---|---|---|---|
| POST | `/nodos` | `{"n":4}` | Crea N nodos (mínimo 4) y ejecuta la elección Bully |
| GET | `/coordinador` | – | Devuelve el coordinador actual |
| POST | `/nodos/{id}/caer` | – | Marca un nodo como caído y vuelve a elegir coordinador |
| POST | `/bizantinos` | `{"ids":[1,2]}` | Define qué nodos son bizantinos |
| POST | `/rondas` | `{"ordenId":101,"monto":250,"rondas":3}` | Ejecuta rondas de consenso sobre una orden |
| POST | `/experimento` | `{"n":4,"rondas":5}` | Compara 0, 1 y 2 nodos bizantinos |
| GET | `/experimento/grafico` | – | Devuelve el gráfico PNG (JFreeChart) |

## 7. Prueba rápida por terminal

Con `ms-consenso` en ejecución:

```bash
B=http://localhost:8086/api/consenso

# Parte 1: nodos y coordinador (Bully)
curl -s -X POST $B/nodos -H "Content-Type: application/json" -d '{"n":4}' | jq
curl -s -X POST $B/nodos/4/caer | jq

# Parte 2: consenso sin bizantinos
curl -s -X POST $B/nodos -H "Content-Type: application/json" -d '{"n":4}' > /dev/null
curl -s -X POST $B/bizantinos -H "Content-Type: application/json" -d '{"ids":[]}' > /dev/null
curl -s -X POST $B/rondas -H "Content-Type: application/json" -d '{"ordenId":101,"monto":250,"rondas":3}' | jq

# Parte 3: uno y dos nodos bizantinos
curl -s -X POST $B/bizantinos -H "Content-Type: application/json" -d '{"ids":[1]}' > /dev/null
curl -s -X POST $B/rondas -H "Content-Type: application/json" -d '{"ordenId":102,"monto":250,"rondas":1}' | jq '.rondas[0]'
curl -s -X POST $B/bizantinos -H "Content-Type: application/json" -d '{"ids":[1,2]}' > /dev/null
curl -s -X POST $B/rondas -H "Content-Type: application/json" -d '{"ordenId":103,"monto":250,"rondas":1}' | jq '.rondas[0]'

# Parte 4: experimento y gráfico
curl -s -X POST $B/experimento -H "Content-Type: application/json" -d '{"n":4,"rondas":5}' | jq
curl -s $B/experimento/grafico -o grafico_bft.png
```

## 8. Resultados obtenidos

| Escenario | Bizantinos (f) | ¿N ≥ 3f + 1? | Consenso |
|---|---|---|---|
| N = 4 | 0 | Sí (4 ≥ 1) | 100 % – APROBADA |
| N = 4 | 1 | Sí (4 ≥ 4) | 100 % – APROBADA |
| N = 4 | 2 | No (4 < 7) | 0 % – SIN CONSENSO |
| N = 7 | 2 | Sí (7 ≥ 7) | APROBADA |

**Conclusión:** el consenso por mayoría solo tolera nodos bizantinos mientras se cumple N ≥ 3f + 1. Con 4 nodos y 2 bizantinos, los nodos honestos reciben votos distintos (el nodo 3 queda INDECISO y el nodo 4 decide SI) y el sistema responde **SIN CONSENSO**. Al subir a 7 nodos, el sistema vuelve a tolerar los mismos 2 bizantinos.

## 9. Uso de IA

Se usó IA como apoyo: **Claude (Anthropic)** para organizar el trabajo, investigar conceptos y redactar, y **GitHub Copilot** para generar código con asistencia. El detalle del porcentaje por sección está en el informe de la práctica.
