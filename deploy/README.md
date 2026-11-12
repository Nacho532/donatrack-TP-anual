# Despliegue de DonaTrack (Entrega 6)

Todo el sistema corre en **una máquina virtual en la nube** con Docker Compose: los seis servicios, la
infraestructura (MySQL, MongoDB, RabbitMQ, n8n) y el stack de observabilidad (Prometheus, Grafana, Loki,
Promtail, Zipkin y autoheal). El único puerto público es el del gateway (nginx).

Diagramas: `docs/diagrams/diagramasE6/despliegue.png` y `microservicios.png` (fuentes `.puml`).

## 1. Crear la máquina virtual

Cualquier proveedor sirve (AWS EC2, Google Compute Engine, Azure, DigitalOcean, Oracle Cloud Free Tier).
Recomendado para el TP: **2 vCPU y 8 GB de RAM** (seis JVM + bases de datos), 30 GB de disco, Ubuntu 24.04.

Reglas de firewall / security group de entrada:

| Puerto | Origen | Para qué |
|---|---|---|
| 22 | tu IP | SSH (y túneles a las consolas) |
| 80 | 0.0.0.0/0 | el sitio, a través del gateway |
| 443 | 0.0.0.0/0 | solo si se configura HTTPS (paso 6) |

Nada más: las bases, RabbitMQ y las consolas de monitoreo no se publican.

## 2. Instalar Docker

```bash
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER && newgrp docker
docker compose version
```

## 3. Bajar el código y configurar los secretos

```bash
git clone <url-del-repositorio> donatrack && cd donatrack/deploy
cp .env.example .env
nano .env        # completar todas las claves (openssl rand -hex 32 para las claves internas)
```

`URL_PUBLICA` es la dirección con la que se entra (por ejemplo `http://<ip-publica>`): va en los emails de
bienvenida y en los enlaces de seguimiento. `.env` no se sube al repositorio.

## 4. Levantar todo

```bash
docker compose up -d --build      # la primera vez compila las imágenes (unos minutos)
docker compose ps                 # todos deberían quedar "healthy"
```

El sitio queda en `http://<ip-publica>/`. La persona administradora inicial es `ADMIN_EMAIL` / `ADMIN_PASSWORD`.

Actualizar a una versión nueva: `git pull && docker compose up -d --build`.

## 5. Observabilidad y monitoreo

Las consolas escuchan solo en `127.0.0.1` de la VM. Se abren con un túnel SSH desde tu computadora:

```bash
ssh -L 3000:localhost:3000 -L 9090:localhost:9090 -L 9411:localhost:9411 -L 15672:localhost:15672 usuario@<ip-publica>
```

| Consola | URL (con el túnel) | Qué muestra |
|---|---|---|
| Grafana | http://localhost:3000 | tablero "DonaTrack · servicios": servicios arriba, requests, errores 5xx, latencia p95, heap, 429 del rate limiting y logs; explorar logs (Loki) y trazas (Zipkin) |
| Prometheus | http://localhost:9090 | métricas y **Alerts** (ServicioCaido, MuchosErrores5xx, RespuestasLentas, MemoriaJvmAlta) |
| Zipkin | http://localhost:9411 | trazas por request; cada línea de log lleva `[servicio,traceId,spanId]` |
| RabbitMQ | http://localhost:15672 | colas, mensajes y DLQ |

- **Métricas:** cada servicio expone `/actuator/prometheus` (Micrometer) en la red interna; el gateway no publica `/actuator`.
- **Trazas:** Micrometer Tracing con Brave envía a Zipkin (`TRACING_PROBABILIDAD` regula qué porcentaje se traza).
- **Logs:** Promtail lee la salida de todos los contenedores y la manda a Loki; en Grafana, el `traceId` de una línea abre la traza.
- **Autorestart:** cada imagen tiene un `HEALTHCHECK` contra `/actuator/health/liveness`. Si el proceso termina,
  `restart: unless-stopped` lo levanta; si queda colgado (healthcheck fallando), **autoheal** reinicia el contenedor.

Probar el autorestart: `docker compose exec logistica-service kill 1` (se cae y vuelve) o pausarlo con
`docker compose pause logistica-service` y ver cómo autoheal lo reinicia cuando queda `unhealthy`.

## 6. Seguridad

- **Rate limiting:** nginx limita por IP (20 req/s al sitio, 10/min a ingreso y registro, 5/s al GraphQL) y responde 429.
  El SSR además bloquea el ingreso de una IP después de 5 intentos fallidos en 5 minutos.
- **HTTPS (recomendado):** con un dominio apuntando a la VM, agregar un certificado de Let's Encrypt al gateway
  (por ejemplo, reemplazar la imagen de nginx por `jonasal/nginx-certbot` o terminar TLS en el balanceador del proveedor).
- Los secretos solo viven en `.env`. Los servicios se hablan por la red interna con JWT (personas) o con la clave interna (servicio a servicio).

## 7. Web service GraphQL

`POST http://<ip-publica>/donaciones-service/graphql` con `Authorization: Bearer <token de ADMIN>`
(el token se obtiene con `POST /auth/login` desde la VM o por el túnel). Ejemplo:

```graphql
{
  donaciones(filtro: { estados: [EN_DEPOSITO, ASIGNADA], categoriaId: 2, registradaDesde: "2026-11-01" }, tamanio: 20) {
    id
    subcategoriaNombre
    cantidadTotal
    unidad
    estado
    entidadRazonSocial
  }
}
```

Quien consulta elige los campos y combina los filtros (estados, donante, entidad, categoría, subcategorías y
rango de fechas de registro).
