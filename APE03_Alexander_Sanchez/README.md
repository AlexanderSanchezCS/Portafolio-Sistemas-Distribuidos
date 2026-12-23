<div align="center">

# Sincronización de Procesos

### APE 3 · Exclusión mutua, semáforos y problemas clásicos de concurrencia

![Java](https://img.shields.io/badge/Java-17%20%2F%2021-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-Microservicios-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![JavaScript](https://img.shields.io/badge/Frontend-JavaScript%20%2F%20React-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)

**Universidad Nacional de Loja** · Carrera de Computación · Sistemas Distribuidos · 6.º ciclo

**Docente:** Ing. José Guamán  **Autor:** Alexander Sánchez (Grupo 3)

</div>

---

## Contenido

- [Descripción](#descripción)
- [Ejercicios](#ejercicios)
- [Requisitos](#requisitos)
- [Ejercicio 3: Productor-Consumidor](#ejercicio-3-productor-consumidor)
- [Ejecutar los demás ejercicios](#ejecutar-los-demás-ejercicios)
- [Problemas comunes](#problemas-comunes)

---

## Descripción

La práctica resuelve cinco problemas clásicos de concurrencia. Cada ejercicio es un backend en Spring Boot, que aplica el mecanismo de sincronización, y un frontend web que permite lanzar la simulación y observar el resultado. Todos se levantan con Docker Compose.

El trabajo fue grupal (Grupo 3). **El Ejercicio 3 (Productor-Consumidor) es el desarrollado por el autor**; los demás corresponden a los otros integrantes del grupo y se incluyen para que la práctica quede completa. El informe del grupo es [`APE3_Alexander_Sanchez_Grupo_3.pdf`](APE3_Alexander_Sanchez_Grupo_3.pdf).

---

## Ejercicios

| Ejercicio | Problema | Mecanismo | Backend | Frontend |
|:--:|:--|:--|:--:|:--:|
| [1](EJERCICIO1) | Estacionamiento con 4 espacios | `Semaphore(4, true)` | `:8080` | [`:3001`](http://localhost:3001) |
| [2](EJERCICIO2) | Cajero con cuenta compartida | Mutex (`ReentrantLock`) | `:8080` | [`:3000`](http://localhost:3000) |
| [**3**](EJERCICIO3) | **Productor-Consumidor (almacén de 5 piezas)** | **3 microservicios coordinados por el almacén** | **`:8080` a `:8082`** | [**`:5500`**](http://localhost:5500) |
| [4](EJERCICIO4) | Puente de un solo carril | Exclusión por sentido con lotes equitativos | `:8080` | [`:3000`](http://localhost:3000) |
| [5](EJERCICIO5) | Centro de impresión (diseño → revisión → impresión) | Semáforos encadenados | `:8081` | [`:3001`](http://localhost:3001) |

> Varios ejercicios usan los mismos puertos. **Ejecuta uno a la vez** y apágalo con `docker compose down` antes de levantar el siguiente.

---

## Requisitos

- Git y Docker con Compose v2 (`docker compose version`).
- Conexión a internet la primera vez, para descargar las imágenes de Maven, Java, Node y Nginx.

```bash
git clone https://github.com/AlexanderSanchezCS/Portafolio-Sistemas-Distribuidos.git
cd Portafolio-Sistemas-Distribuidos/APE03_Alexander_Sanchez
```

---

## Ejercicio 3: Productor-Consumidor

```mermaid
flowchart LR
    UI["Panel web<br/>:5500"] --> P["productor-service<br/>:8081"]
    UI --> C["consumidor-service<br/>:8082"]
    UI --> A
    P -- "depositar pieza" --> A["almacen-service<br/>:8080<br/>capacidad 5"]
    C -- "retirar pieza" --> A
```

El **almacén** tiene capacidad para 5 piezas y es el único que guarda el estado. Los productores se bloquean cuando el almacén está lleno y los consumidores cuando está vacío, de modo que nunca se supera la capacidad ni se consume una pieza inexistente.

```bash
cd EJERCICIO3
docker compose up -d --build   # la primera vez tarda unos minutos
docker compose ps              # los 4 contenedores deben estar Up
```

Abrir **http://localhost:5500**. En la parte superior, los 3 servicios deben aparecer como `UP`.

**Prueba:**

1. Productores (2 hilos, 5 piezas cada uno) → **Ejecutar**: el almacén llega a 5/5 y 2 productores quedan bloqueados.
2. Consumidores (2 hilos, 5 piezas cada uno) → **Ejecutar**: Producidas 10 = Consumidas 10, ocupación 0/5 y ocupación máxima 5.

```bash
docker compose restart almacen productor consumidor   # reinicia los contadores
docker compose down                                   # apagar
```

---

## Ejecutar los demás ejercicios

Todos siguen el mismo patrón desde la carpeta `APE03_Alexander_Sanchez`:

```bash
cd EJERCICIOn                  # n = 1, 2, 4 o 5
docker compose up -d --build
docker compose ps
# ... abrir el frontend indicado abajo ...
docker compose down
cd ..
```

| Ejercicio | Abrir | Qué comprobar |
|:--:|:--|:--|
| 1 | http://localhost:3001 | Con **Simular 10 vehículos simultáneos**, solo 4 autos ocupan espacios a la vez y los demás esperan hasta que uno salga. |
| 2 | http://localhost:3000 | Con **Ejecutar Simulación**, tres procesos retiran y depositan sobre un saldo inicial de $1000; el registro muestra que cada operación se hace con el candado tomado y el saldo final es coherente. |
| 4 | http://localhost:3000 | Nunca cruzan vehículos en sentidos opuestos a la vez (`!(Norte > 0 && Sur > 0)`) y ningún sentido espera indefinidamente. Detalle en [`EJERCICIO4/README.md`](EJERCICIO4/README.md). |
| 5 | http://localhost:3001 | Con **Iniciar Flujo de Impresión**, cada trabajo pasa siempre por diseño, revisión e impresión, en ese orden. |

---

## Problemas comunes

| Síntoma | Solución |
|:--|:--|
| `port is already allocated` | Otro ejercicio sigue encendido: entra a su carpeta y ejecuta `docker compose down`. |
| `permission denied` al usar Docker en Linux | `sudo usermod -aG docker $USER` y volver a iniciar sesión. |
| El frontend carga pero no muestra datos | El backend aún está arrancando: espera unos segundos y recarga la página. |

---

<div align="center">

Universidad Nacional de Loja · 2026

</div>
