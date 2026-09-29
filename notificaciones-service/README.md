# notificaciones-service

Envía notificaciones por mail, SMS y WhatsApp. Recibe pedidos por HTTP y eventos de logística por RabbitMQ.

## Levantarlo

```bash
docker compose up -d rabbitmq mysql                      # desde la raíz del repo
mvn -pl notificaciones-service -am install -DskipTests   # compila common-lib + el servicio
mvn -pl notificaciones-service spring-boot:run           # o Run de NotificacionesServiceApplication en IntelliJ
```

Variables útiles (todas tienen valor por defecto): `NOTIFICACIONES_DB_URL`, `NOTIFICACIONES_DB_USER`,
`NOTIFICACIONES_DB_PASSWORD`, `RABBITMQ_HOST`, `MAIL_USERNAME`, `MAIL_APP_PASSWORD`, `TWILIO_ACCOUNT_SID`,
`TWILIO_AUTH_TOKEN`, `NOTIF_REINTENTOS_MAX`, `NOTIF_REINTENTOS_ESPERA` (formato ISO-8601, por ejemplo `PT30S`).

### Migración desde la versión anterior (una sola vez)

1. **Base:** cambió la clave de `destinatario` y se agrandó `motivo`. `ddl-auto=update` no modifica
   columnas existentes, así que hay que recrear el esquema de desarrollo:
   `DROP DATABASE notificaciones;` (se vuelve a crear solo al arrancar).
2. **RabbitMQ:** las colas `q.logistica.*` ahora tienen dead-letter. Rabbit no deja cambiar argumentos de una
   cola existente (`PRECONDITION_FAILED`), así que hay que borrarlas desde la consola (http://localhost:15672,
   pestaña *Queues*) o con `rabbitmqctl delete_queue <nombre>`. Se vuelven a crear al arrancar.

## API

| Método | Ruta | Qué hace |
|---|---|---|
| `PUT` | `/api/v1/destinatarios/{tipo}/{idExterno}` | Reemplaza los contactos de un destinatario (idempotente). |
| `GET` | `/api/v1/destinatarios/{tipo}/{idExterno}` | Contactos activos. |
| `POST` | `/api/v1/notificaciones` | Notifica a todos los contactos de un destinatario. |
| `GET` | `/api/v1/notificaciones?tipoDestinatario=DONANTE&idDestinatario=5` | Historial de un destinatario. |
| `GET` | `/api/v1/notificaciones/{id}` | Detalle con historial de estados. |

`tipo` es `DONANTE`, `ENTIDAD_BENEFICIARIA` o `ADMINISTRADOR`; `idExterno` es el id que les da donaciones-service.

```json
PUT /api/v1/destinatarios/ENTIDAD_BENEFICIARIA/7
{ "contactos": [ { "medio": "EMAIL", "contacto": "rep1@entidad.org" },
                 { "medio": "WHATSAPP", "contacto": "+5491100000000" } ] }

POST /api/v1/notificaciones
{ "tipoDestinatario": "ENTIDAD_BENEFICIARIA", "idDestinatario": 7,
  "asunto": "Nueva donación asignada", "texto": "Se te asignó una donación de alimentos." }
```

Con `"tipoDestinatario": "ADMINISTRADOR"` y sin `idDestinatario` se notifica a todas las personas administradoras.
Por compatibilidad, un cuerpo con solo `destinatarioId` (lo que manda incentivos-service) se toma como `DONANTE`.

Errores: `400` datos inválidos, `404` destinatario o notificación inexistente, `409` conflicto, `500` imprevisto.
El cuerpo siempre es `{ "codigo": "...", "mensaje": "..." }`.

## RabbitMQ

| Cola | Routing key | Para qué |
|---|---|---|
| `q.logistica.inicio-ruta` | `logistica.ruta.iniciada` | Avisar a donantes y entidades que el camión salió (con link al mapa). |
| `q.logistica.entrega-exitosa` | `logistica.entrega.exitosa` | Comprobante de entrega (fecha, hora, camión) a donante y entidad. |
| `q.logistica.entrega-fallida` | `logistica.entrega.fallida` | Aviso a donante, entidad y todas las personas administradoras. |
| `<cola>.dlq` | (vía `donatrack.dlx`) | Mensajes que fallaron 3 veces o no se pudieron leer. Quedan para revisar. |
| `q.notificaciones.reintentos.espera` | — | Sala de espera de reintentos (sin consumidor, TTL = espera). |
| `q.notificaciones.reintentos` | — | Reintentos de envío cuya espera venció. |

- **Mensaje roto:** el listener lo intenta 3 veces con espera creciente y después lo rechaza sin volver a la
  cola, así Rabbit lo mueve a la DLQ en lugar de reentregarlo para siempre.
- **Mail o SMS caído:** la notificación queda `REINTENTANDO` y se programa otro intento según
  `notificaciones.reintentos.*`. Al agotar los intentos queda `FALLIDA` con el motivo en el historial.
- **Evento repetido:** se deduplica por `message-id` y destinatario (tabla `evento_procesado`).

## Tests

```bash
mvn -pl notificaciones-service -am verify                          # unitarios (no necesitan infraestructura)
DONATRACK_IT=true mvn -pl notificaciones-service -am verify         # + integración contra RabbitMQ y MySQL reales
```
