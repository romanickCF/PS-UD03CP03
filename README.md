# PS-UD03CP03 – Servidor UDP de Métricas de Sistema y Tiempo

Caso práctico 3 de Programación de Servicios y Procesos: un servidor y un cliente que se comunican por UDP.

## Archivos

| Archivo | Descripción |
|---|---|
| `src/ServidorMetricasUDP.java` | Servidor UDP que escucha en el puerto **7070** |
| `src/ClienteMetricasUDP.java` | Cliente UDP que envía comandos al servidor (`localhost:7070`) |

## Cómo ejecutarlo

1. Ejecutar `ServidorMetricasUDP`. Se queda escuchando de forma indefinida.
2. Ejecutar `ClienteMetricasUDP` y escribir los comandos por teclado.
3. Escribir `SALIR` para cerrar el cliente.

## Comandos y formato de las respuestas

El servidor recibe el comando como texto (`String`) en el datagrama, sin distinguir mayúsculas y minúsculas. Envía la respuesta en un nuevo datagrama a la IP y puerto de origen (`peticion.getAddress()` y `peticion.getPort()`).

| Comando | Respuesta | Ejemplo |
|---|---|---|
| `TIME` | Fecha y hora actual en formato ISO-8601 con zona horaria (`OffsetDateTime.now()`) | `2026-12-08T00:19:32.368263691+01:00` |
| `RAM` | Memoria instalada (`totalMemory()`) y libre (`freeMemory()`) en bytes | `Memoria instalada: 102760448 bytes \| Memoria libre: 99855400 bytes` |
| `PING` | La cadena `PONG` | `PONG` |

**Formato de RAM:** `Memoria instalada: <bytes> bytes | Memoria libre: <bytes> bytes`. Los dos campos van separados por ` | ` (barra vertical con un espacio a cada lado).

## Comando no reconocido

Si el servidor recibe un comando que no es `TIME`, `RAM` ni `PING`, responde:

```
Error: comando no reconocido '<comando recibido>'
```

Ejemplo: `Error: comando no reconocido 'HOLA'`

Además, el cliente valida los comandos antes de enviarlos. Si el usuario escribe uno que no es válido, el cliente no lo envía y muestra:

```
Comando no válido. Usa: TIME, RAM, PING o SALIR
```

## Timeout del cliente

El cliente configura `socket.setSoTimeout(3000)`. Si la respuesta no llega en 3 segundos, se captura `SocketTimeoutException` y se muestra:

```
Error: Paquete UDP perdido o servidor inalcanzable
```

El cliente sigue funcionando y puede enviar otro comando.

## Consola

El cliente muestra la petición enviada y la respuesta recibida. El servidor muestra cada petición recibida con la IP y el puerto de origen.

**Servidor:**
```
Servidor UDP escuchando en puerto 7070
Recibido de /127.0.0.1:54254-> TIME
Recibido de /127.0.0.1:54254-> RAM
Recibido de /127.0.0.1:54254-> PING
```

**Cliente:**
```
Cliente UDP de métricas. Servidor: localhost:7070
Comandos: TIME, RAM, PING, SALIR
Comando> hola
Comando no válido. Usa: TIME, RAM, PING o SALIR
Comando> time
Petición enviada: TIME
Respuesta: 2026-12-08T00:19:32.368263691+01:00
Comando> RAM
Petición enviada: RAM
Respuesta: Memoria instalada: 102760448 bytes | Memoria libre: 99855400 bytes
Comando> PING
Petición enviada: PING
Respuesta: PONG
Comando> salir
Cliente finalizado
```

## Cierre de sockets

Los dos programas abren el `DatagramSocket` con *try-with-resources*, así que el socket se cierra automáticamente al salir del bloque. En el cliente pasa al escribir `SALIR`. En el servidor pasa si ocurre una excepción.
