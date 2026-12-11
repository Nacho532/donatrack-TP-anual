# Diagramas de DonaTrack

Todos los diagramas que pide el Trabajo Práctico Anual 2026, hechos a partir del código de la rama `E6`.

Cada diagrama tiene tres archivos con el mismo nombre:

- **`.png`**: para ver o pegar en un documento.
- **`.svg`**: el mismo diagrama, con zoom sin perder calidad. Conviene abrirlo en el navegador para los diagramas grandes.
- **`.puml`**: la fuente en PlantUML, para editarlo.

## Qué pide el TP y dónde está

| Entrega | Entregable pedido | Diagramas |
|---|---|---|
| 1 | Modelo de dominio: un diagrama de clases por servicio | `03-clases/` |
| 1 | Arquitectura física y lógica (despliegue, componentes, etc.) | `02-arquitectura/componentes`, `02-arquitectura/despliegue` |
| 1 | Diagrama general de casos de uso | `01-casos-de-uso/casos-de-uso` |
| 1 | Bocetos de interfaz | no son diagramas: están en `docs/bocetos` |
| 2 | Clases actualizadas | `03-clases/` (incluye Observer, State y Strategy) |
| 2 | Despliegue y componentes | `02-arquitectura/` |
| 2 | Diagramas complementarios | `05-estados/`, `06-secuencias/`, `02-arquitectura/eventos-rabbitmq` |
| 3 | Clases por servicio con logística | `03-clases/logistica-service` |
| 3 | Despliegue con las integraciones concretas | `02-arquitectura/despliegue`, `02-arquitectura/eventos-rabbitmq` |
| 4 | Diagrama entidad-relación físico por servicio | `04-modelo-de-datos/` (DER de cada base MySQL y modelo documental de MongoDB) |
| 5 | Cliente liviano MVC y servicio de autenticación | `03-clases/ssr-cliente-liviano`, `03-clases/authentication-service`, `06-secuencias/00-autenticacion-y-autorizacion` |
| 6 | Despliegue de la solución actual | `02-arquitectura/despliegue` |
| 6 | Propuesta de arquitectura de microservicios | `02-arquitectura/microservicios-propuesta` |
| Enunciado | Estados de una donación (figura 2) | `05-estados/estados-donacion` |
| Flujos de prueba | Flujos 1 a 8, errores 1 a 3 y resiliencia | `06-secuencias/` |

## Contenido

### 01 · Casos de uso

- `casos-de-uso`: actores humanos (visitante, donante humana o jurídica, entidad beneficiaria, administradora, chofer) y sistemas externos (planificador de rutas, GPS, tareas programadas, n8n, proveedores de mensajería). Cubre los requerimientos de UI/UX 1 a 20.

### 02 · Arquitectura

- `componentes`: arquitectura lógica. Gateway, SSR, los cinco servicios con su base, RabbitMQ y los sistemas externos. Indica qué viaja por REST y qué por eventos.
- `despliegue`: arquitectura física actual. Cloudflare, el VPS con Docker, cada contenedor con su imagen y puerto, volúmenes, subdominios, rate limiting y observabilidad (Prometheus, Loki, Promtail, Grafana, Zipkin y autoheal).
- `eventos-rabbitmq`: integración asincrónica. Productores, exchange `donatrack.exchange`, cada cola con su routing key y quién la consume, dead letters y reintentos.
- `microservicios-propuesta`: bonus de la Entrega 6. Cómo quedaría con API Gateway, Service Registry (Eureka), Config Server y varias instancias por servicio. Es una propuesta: no está implementada.

### 03 · Clases (al menos un diagrama por servicio)

- `authentication-service`: Usuario, Rol, UsuarioFactory, emisión de JWT y outbox transaccional (`EventoPendiente`).
- `donaciones-service-dominio`: donantes, entidades beneficiarias, necesidades, catálogo y donaciones con su historial.
- `donaciones-service-estados-y-asignacion`: patrón State del estado de la donación y patrón Strategy de los algoritmos de asignación.
- `donaciones-service-servicios-y-eventos`: servicios, tareas programadas y observers que avisan a logística (HTTP) y al resto (RabbitMQ).
- `logistica-service`: camiones, depósito, donaciones a entregar, rutas, entregas, y los puertos y adaptadores hacia el planificador y donaciones.
- `incentivos-service`: categorías, misiones (herencia `CondicionMision`), insignias, ranking mensual, y observers hacia n8n y notificaciones.
- `notificaciones-service`: destinatarios, notificaciones con política de reintentos, idempotencia, y los canales email, SMS y WhatsApp (Adapter).
- `ssr-cliente-liviano`: MVC con Thymeleaf, sesión del usuario (el JWT queda en el servidor), interceptores y clientes HTTP.

### 04 · Modelo de datos

- `der-authentication`, `der-donaciones`, `der-incentivos`, `der-notificaciones`: DER físico de cada base MySQL, con tablas, columnas, tipos, claves e índices.
- `modelo-documental-logistica`: colecciones de MongoDB, subdocumentos embebidos y referencias.

### 05 · Estados

- `estados-donacion`: trazabilidad completa, con las transiciones exactas que permite el código.
- `estados-necesidad`: abierta, parcialmente satisfecha y satisfecha, y la renovación automática de las recurrentes.
- `estados-logistica`: ruta, entrega, camión y donación a entregar.
- `estados-notificacion`: envío con reintentos.

### 06 · Secuencias

| Archivo | Flujo |
|---|---|
| `00-autenticacion-y-autorizacion` | Inicio de sesión, uso del JWT y flujo de error 1 |
| `01-importacion-csv-y-primer-acceso` | Flujo 1 |
| `02-alta-de-necesidad` | Flujo 2 (y flujo de error 2 para necesidades) |
| `03-recepcion-y-segmentacion` | Flujo 3 (y flujo de error 2 para bienes vencidos) |
| `04-matchmaking-y-asignacion` | Flujo 4 |
| `05-planificacion-de-rutas` | Flujo 5 |
| `06-seguimiento-y-confirmacion-de-entrega` | Flujos 6 y 7 |
| `07-entrega-fallida` | Flujo de error 3 |
| `08-incentivos-difusion-y-ranking` | Flujo 8 |
| `09-resiliencia` | Flujo de resiliencia |
| `10-registro-y-vinculacion` | Registro propio (requerimiento 3) y vinculación con un perfil ya cargado |

## Cómo editarlos

Las fuentes son PlantUML. Todas incluyen `estilo.iuml` (colores y tipografía comunes); los DER también incluyen `04-modelo-de-datos/estilo-der.iuml`.

- **En VS Code:** extensión *PlantUML* (jebbs). Con `Alt+D` se ve la vista previa.
- **Para volver a generar las imágenes** (necesita Java y Graphviz), desde la raíz del repo:

  ```bash
  java -DPLANTUML_LIMIT_SIZE=8192 -jar plantuml.jar -tpng -tsvg -charset UTF-8 "diagramas/*/*.puml"
  ```

  `PLANTUML_LIMIT_SIZE` evita que se recorten los diagramas más anchos.
