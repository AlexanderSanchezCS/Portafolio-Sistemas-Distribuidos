# ms-consenso

Microservicio de simulación BFT con elección Bully. Requiere Java 21 y Maven.
No utiliza base de datos ni RabbitMQ. Desde esta carpeta:

```bash
mvn spring-boot:run
```

Escucha en `http://localhost:8086`. `POST /nodos` configura cuatro nodos por
defecto si se omite `n` (el mínimo permitido es cuatro). Ejemplos:

```bash
# Crear cuatro nodos y elegir coordinador
curl -X POST http://localhost:8086/api/consenso/nodos \
  -H 'Content-Type: application/json' -d '{"n":4}'

# Consultar coordinador
curl http://localhost:8086/api/consenso/coordinador

# Simular la caída del nodo 4
curl -X POST http://localhost:8086/api/consenso/nodos/4/caer

# Marcar los nodos 1 y 2 como bizantinos (ids: [] los deja a todos honestos)
curl -X POST http://localhost:8086/api/consenso/bizantinos \
  -H 'Content-Type: application/json' -d '{"ids":[1,2]}'

# Ejecutar tres rondas para una orden
curl -X POST http://localhost:8086/api/consenso/rondas \
  -H 'Content-Type: application/json' \
  -d '{"ordenId":101,"monto":250.0,"rondas":3}'

# Ejecutar experimento para f = 0, 1 y 2
curl -X POST http://localhost:8086/api/consenso/experimento \
  -H 'Content-Type: application/json' -d '{"n":4,"rondas":5}'

# Descargar/visualizar el PNG con porcentajes acumulados de experimentos
curl http://localhost:8086/api/consenso/experimento/grafico --output consenso.png
```
