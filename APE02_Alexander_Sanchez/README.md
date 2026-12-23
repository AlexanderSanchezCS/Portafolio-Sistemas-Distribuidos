<div align="center">

# Cliente-Servidor con Archivos de Texto

### APE 2 · Arquitectura de sistemas distribuidos con un canal de comunicación en archivo

![Python](https://img.shields.io/badge/Python-3.8+-3776AB?style=for-the-badge&logo=python&logoColor=white)
![Dependencias](https://img.shields.io/badge/Dependencias-Ninguna-2E7D32?style=for-the-badge)

**Universidad Nacional de Loja** · Carrera de Computación · Sistemas Distribuidos · 6.º ciclo

**Docente:** Ing. José Guamán  **Autor:** Alexander Sánchez

</div>

---

## Contenido

- [Descripción](#descripción)
- [Funcionamiento](#funcionamiento)
- [Estructura](#estructura)
- [Ejecución](#ejecución)
- [Salida esperada](#salida-esperada)

---

## Descripción

El cliente y el servidor son dos programas independientes que no se comunican por red, sino a través de **dos archivos de texto** que funcionan como canal:

| Archivo | Quién escribe | Quién lee | Contenido |
|:--|:--|:--|:--|
| `comunicacion/entrada_servidor.txt` | Cliente | Servidor | Mensajes enviados |
| `comunicacion/salida_servidor.txt` | Servidor | Cliente | Respuestas (el mensaje en mayúsculas) |

Los archivos quedan como evidencia de toda la comunicación, que es lo que pide la guía.

---

## Funcionamiento

```mermaid
sequenceDiagram
    participant C as cliente.py
    participant E as entrada_servidor.txt
    participant S as servidor.py
    participant R as salida_servidor.txt
    C->>E: escribe "hola"
    loop cada 1 s
        S->>E: lee líneas nuevas
    end
    S->>R: escribe "HOLA"
    loop hasta 10 s
        C->>R: busca una línea nueva
    end
    R-->>C: "HOLA"
```

- **Servidor** (`servidor.py`): revisa el archivo de entrada cada segundo y procesa solo las líneas nuevas, de modo que si se reinicia no repite mensajes anteriores.
- **Cliente** (`cliente.py`): agrega el mensaje al archivo de entrada, simula una latencia de 2 s y espera la respuesta hasta 10 s. Si no llega, avisa que el servidor podría no estar en ejecución.

---

## Estructura

```
APE02_Alexander_Sanchez/
├── APE2_Alexander_Sánchez.pdf   # Informe
├── README.md
├── servidor.py
└── cliente.py
../comunicacion/                 # Se crea al ejecutar (canal de archivos)
```

---

## Ejecución

Requisito: Python 3.8 o superior. No necesita librerías externas. En Windows se usa `python` en lugar de `python3` y `type` en lugar de `cat`.

```bash
git clone https://github.com/AlexanderSanchezCS/Portafolio-Sistemas-Distribuidos.git
cd Portafolio-Sistemas-Distribuidos/APE02_Alexander_Sanchez
mkdir -p ../comunicacion
```

**Terminal 1: servidor** (queda en ejecución)

```bash
python3 servidor.py
```

**Terminal 2: cliente** (en la misma carpeta)

```bash
python3 cliente.py
```

Escribe, por ejemplo, `hola`, `sistemas distribuidos` y `prueba 3`, y termina con `salir`.

**Terminal 3: evidencia del canal**

```bash
cat ../comunicacion/entrada_servidor.txt
cat ../comunicacion/salida_servidor.txt
```

Para detener el servidor: `Ctrl + C` en la Terminal 1.

---

## Salida esperada

**Cliente:**

```text
Mensaje (o 'salir'): hola
Mensaje enviado, esperando respuesta...
Respuesta: HOLA
Mensaje (o 'salir'): prueba 3
Mensaje enviado, esperando respuesta...
Respuesta: PRUEBA 3
Mensaje (o 'salir'): salir
```

**Servidor:**

```text
Servidor activo. Esperando mensajes... (Ctrl+C para salir)
Procesado: 'hola' -> 'HOLA'
Procesado: 'prueba 3' -> 'PRUEBA 3'
```

**Archivos del canal:**

```text
$ cat ../comunicacion/entrada_servidor.txt
hola
prueba 3
$ cat ../comunicacion/salida_servidor.txt
HOLA
PRUEBA 3
```

---

<div align="center">

Universidad Nacional de Loja · 2026

</div>
