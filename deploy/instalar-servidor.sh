#!/usr/bin/env bash
# =====================================================================================================
#  DonaTrack · Instalación completa en un servidor Ubuntu limpio
# -----------------------------------------------------------------------------------------------------
#  Qué hace, en orden:
#    1. Pide los datos que no se pueden inventar (dominio, administradora, Gmail, Twilio, planificador).
#    2. Prepara el sistema: actualizaciones, zona horaria, firewall (22 y 80), swap si hace falta, Docker.
#    3. Descarga el repositorio por SSH en /diseno/codigo (o lo actualiza si ya está).
#    4. Genera solo las contraseñas internas (MySQL, RabbitMQ, claves entre servicios, Grafana).
#    5. Escribe la configuración en /diseno/servidor y levanta los 17 contenedores:
#       mysql, mongodb, rabbitmq, zipkin, n8n, los 6 servicios, gateway (nginx), prometheus, loki,
#       promtail, autoheal y grafana.
#    6. Muestra el resumen: direcciones, contraseñas y lo que queda por hacer en Cloudflare.
#
#  Requisitos antes de ejecutarlo:
#    - Ubuntu 22.04 o 24.04, usuario root.
#    - Clave SSH de root autorizada en GitHub para el repositorio (deploy key o la de tu cuenta).
#
#  Uso:
#    bash instalar-servidor.sh
#
#  Se puede volver a ejecutar: reutiliza las respuestas y las contraseñas guardadas, actualiza el
#  código, vuelve a compilar y recrea los contenedores. Los datos (bases, colas, fotos) no se tocan.
#  Todo queda dentro de /diseno.
# =====================================================================================================
set -euo pipefail

BASE=/diseno
CODIGO=$BASE/codigo
SERVIDOR=$BASE/servidor
ENVD=$SERVIDOR/env
LOGS=$SERVIDOR/logs
SECRETOS=$SERVIDOR/secretos.txt
RESPUESTAS=$SERVIDOR/instalacion.conf
RED=donatrack
ZONA=America/Argentina/Buenos_Aires
SERVICIOS_CAIDOS=()

# ------------------------------------------------------------------------------- utilidades de pantalla
if [ -t 1 ]; then
  NEGRITA=$'\e[1m'; VERDE=$'\e[32m'; AMARILLO=$'\e[33m'; ROJO=$'\e[31m'; AZUL=$'\e[36m'; NORMAL=$'\e[0m'
else
  NEGRITA=""; VERDE=""; AMARILLO=""; ROJO=""; AZUL=""; NORMAL=""
fi
paso()  { printf '\n%s==> %s%s\n' "$NEGRITA$AZUL" "$1" "$NORMAL"; }
ok()    { printf '%s  ✔ %s%s\n' "$VERDE" "$1" "$NORMAL"; }
aviso() { printf '%s  ! %s%s\n' "$AMARILLO" "$1" "$NORMAL"; }
falla() { printf '%s  ✘ %s%s\n' "$ROJO" "$1" "$NORMAL" >&2; exit 1; }

# preguntar VARIABLE "Pregunta" "valor por defecto"   (Enter = valor por defecto)
preguntar() {
  local variable=$1 texto=$2 defecto=${3:-} respuesta
  if [ -n "$defecto" ]; then
    read -r -p "  $texto [$defecto]: " respuesta
  else
    read -r -p "  $texto: " respuesta
  fi
  printf -v "$variable" '%s' "${respuesta:-$defecto}"
}

# preguntar_obligatorio VARIABLE "Pregunta" "valor por defecto"
preguntar_obligatorio() {
  local variable=$1
  while :; do
    preguntar "$@"
    [ -n "${!variable}" ] && return
    aviso "Este dato es obligatorio."
  done
}

# preguntar_secreto VARIABLE "Pregunta"   (no se muestra lo que se escribe; Enter = vacío)
preguntar_secreto() {
  local variable=$1 texto=$2 respuesta
  read -r -s -p "  $texto: " respuesta
  echo
  printf -v "$variable" '%s' "$respuesta"
}

guardar() { printf '%s=%q\n' "$1" "${!1}"; }

# ------------------------------------------------------------------------------- utilidades de Docker
# recrear NOMBRE argumentos-de-docker-run...   (borra el contenedor si existe y lo crea de nuevo)
recrear() {
  local nombre=$1
  shift
  docker rm -f "$nombre" >/dev/null 2>&1 || true
  docker run -d --name "$nombre" "$@" >/dev/null
}

# esperar_sano NOMBRE [segundos]: espera "healthy" (o "running" si la imagen no tiene chequeo de salud)
esperar_sano() {
  local nombre=$1 limite=${2:-300} pasado=0 estado
  printf '  … esperando a %s ' "$nombre"
  while [ "$pasado" -lt "$limite" ]; do
    estado=$(docker inspect -f '{{if .State.Health}}{{.State.Health.Status}}{{else}}{{.State.Status}}{{end}}' "$nombre" 2>/dev/null || echo "ausente")
    case "$estado" in
      healthy|running) printf '%s(%s)%s\n' "$VERDE" "$estado" "$NORMAL"; return 0 ;;
      exited|dead|ausente) break ;;
    esac
    printf '.'
    sleep 5
    pasado=$((pasado + 5))
  done
  printf '%s(%s)%s\n' "$ROJO" "${estado:-?}" "$NORMAL"
  aviso "$nombre no quedó sano. Últimas líneas del log:"
  docker logs --tail=15 "$nombre" 2>&1 | sed 's/^/      /' || true
  SERVICIOS_CAIDOS+=("$nombre")
  return 0
}

# ===================================================================================== 0. comprobaciones
[ "$(id -u)" -eq 0 ] || falla "Ejecutalo como root (sudo -i)."
command -v apt-get >/dev/null || falla "Este script es para Ubuntu (apt)."
mkdir -p "$ENVD" "$LOGS" "$SERVIDOR/nginx" "$SERVIDOR/prometheus" "$SERVIDOR/promtail"
chmod 700 "$SERVIDOR"

# ===================================================================================== 1. datos
paso "1/9 · Datos de la instalación"
USAR_GUARDADOS=n
if [ -f "$RESPUESTAS" ]; then
  preguntar USAR_GUARDADOS "Hay respuestas guardadas de una instalación anterior. ¿Usarlas? (s/n)" "s"
fi

if [ "$USAR_GUARDADOS" = "s" ]; then
  # shellcheck source=/dev/null
  source "$RESPUESTAS"
  ok "Respuestas cargadas de $RESPUESTAS"
else
  echo "  Enter acepta el valor entre corchetes. Lo opcional se puede dejar vacío."
  echo
  echo "  ${NEGRITA}Repositorio${NORMAL}"
  preguntar_obligatorio REPO "URL SSH del repositorio" "git@github.com:dds-utn/2026-tpa-ma-ma-grupo-01-1.git"
  preguntar_obligatorio RAMA "Rama" "E6"
  echo
  echo "  ${NEGRITA}Dominio${NORMAL} (tiene que estar en Cloudflare)"
  preguntar_obligatorio DOMINIO "Dominio del sitio, sin https:// (ej. donatruck.disponibl.es)"
  DOMINIO=${DOMINIO#http://}; DOMINIO=${DOMINIO#https://}; DOMINIO=${DOMINIO%%/*}
  # Consolas con guion (grafana-donatruck.disponibl.es): el certificado gratis de Cloudflare cubre un solo nivel
  if [ "$(tr -cd '.' <<<"$DOMINIO" | wc -c)" -ge 2 ]; then
    PREFIJO=${DOMINIO%%.*}; RESTO=${DOMINIO#*.}
    DEF_GRAFANA="grafana-$PREFIJO.$RESTO"; DEF_N8N="n8n-$PREFIJO.$RESTO"; DEF_RABBIT="rabbit-$PREFIJO.$RESTO"
  else
    DEF_GRAFANA="grafana.$DOMINIO"; DEF_N8N="n8n.$DOMINIO"; DEF_RABBIT="rabbit.$DOMINIO"
  fi
  preguntar_obligatorio GRAFANA_HOST "Subdominio de Grafana" "$DEF_GRAFANA"
  preguntar_obligatorio N8N_HOST "Subdominio de n8n" "$DEF_N8N"
  preguntar_obligatorio RABBIT_HOST "Subdominio de RabbitMQ" "$DEF_RABBIT"
  echo
  echo "  ${NEGRITA}Administradora del sitio${NORMAL}"
  preguntar_obligatorio ADMIN_EMAIL "Email de la administradora"
  preguntar_secreto ADMIN_PASSWORD "Contraseña (mínimo 8; Enter = generar una)"
  if [ -z "$ADMIN_PASSWORD" ]; then
    ADMIN_PASSWORD="Dona-$(openssl rand -hex 4)-$(openssl rand -hex 4 | tr 'a-f' 'A-F')"
  elif [ "${#ADMIN_PASSWORD}" -lt 8 ]; then
    falla "La contraseña de la administradora tiene que tener al menos 8 caracteres."
  fi
  preguntar_obligatorio CONTACTO_EMAIL "Email de contacto que se muestra en el sitio" "$ADMIN_EMAIL"
  echo
  echo "  ${NEGRITA}Correo saliente (Gmail con contraseña de aplicación)${NORMAL} — opcional, sin esto no salen emails"
  preguntar MAIL_USERNAME "Cuenta de Gmail"
  MAIL_APP_PASSWORD=""
  if [ -n "$MAIL_USERNAME" ]; then
    preguntar_secreto MAIL_APP_PASSWORD "Contraseña de aplicación (16 letras, se le quitan los espacios)"
    MAIL_APP_PASSWORD=${MAIL_APP_PASSWORD// /}
  fi
  preguntar CREDENCIALES_MAX "Máximo de correos de credenciales por importación CSV" "20"
  echo
  echo "  ${NEGRITA}Twilio (SMS y WhatsApp)${NORMAL} — opcional"
  preguntar TWILIO_ACCOUNT_SID "Account SID"
  TWILIO_AUTH_TOKEN=""; TWILIO_SMS_FROM=""
  if [ -n "$TWILIO_ACCOUNT_SID" ]; then
    preguntar_secreto TWILIO_AUTH_TOKEN "Auth Token"
    preguntar TWILIO_SMS_FROM "Número de SMS (ej. +12312723840)"
  fi
  echo
  echo "  ${NEGRITA}Planificador de rutas de la cátedra${NORMAL} — Enter usa las claves que trae el repositorio"
  preguntar ROUTE_API_KEY "API key"
  ROUTE_CLIENT_SECRET=""
  [ -n "$ROUTE_API_KEY" ] && preguntar_secreto ROUTE_CLIENT_SECRET "Client secret"
  echo
  echo "  ${NEGRITA}Depósito${NORMAL} — opcional, se puede cargar después"
  preguntar DEPOSITO_DIRECCION "Dirección del depósito (ej. Medrano 951, CABA)"
  DEPOSITO_LAT=""; DEPOSITO_LON=""
  if [ -n "$DEPOSITO_DIRECCION" ]; then
    preguntar_obligatorio DEPOSITO_LAT "Latitud (ej. -34.5986)"
    preguntar_obligatorio DEPOSITO_LON "Longitud (ej. -58.4202)"
  fi

  {
    echo "# Respuestas de la instalación de DonaTrack ($(date '+%d/%m/%Y %H:%M')). Contiene contraseñas."
    for v in REPO RAMA DOMINIO GRAFANA_HOST N8N_HOST RABBIT_HOST ADMIN_EMAIL ADMIN_PASSWORD CONTACTO_EMAIL \
             MAIL_USERNAME MAIL_APP_PASSWORD CREDENCIALES_MAX TWILIO_ACCOUNT_SID TWILIO_AUTH_TOKEN TWILIO_SMS_FROM \
             ROUTE_API_KEY ROUTE_CLIENT_SECRET DEPOSITO_DIRECCION DEPOSITO_LAT DEPOSITO_LON; do
      guardar "$v"
    done
  } >"$RESPUESTAS"
  chmod 600 "$RESPUESTAS"
  ok "Respuestas guardadas en $RESPUESTAS"
fi

# ===================================================================================== 2. sistema
paso "2/9 · Preparando el sistema (actualizaciones, zona horaria, firewall, swap)"
export DEBIAN_FRONTEND=noninteractive NEEDRESTART_MODE=a
apt-get update -qq
apt-get -y -qq -o Dpkg::Options::=--force-confold upgrade >/dev/null
apt-get -y -qq install ca-certificates curl git nano ufw openssl >/dev/null
timedatectl set-timezone "$ZONA" || true
ok "Sistema actualizado; hora: $(date '+%d/%m/%Y %H:%M')"

ufw allow 22/tcp >/dev/null
ufw allow 80/tcp >/dev/null
ufw --force enable >/dev/null
ok "Firewall activo: puertos 22 (SSH) y 80 (gateway)"

RAM_MB=$(free -m | awk '/^Mem:/ {print $2}')
if [ "$RAM_MB" -lt 7500 ] && ! swapon --show | grep -q .; then
  fallocate -l 4G "$BASE/swapfile"
  chmod 600 "$BASE/swapfile"
  mkswap "$BASE/swapfile" >/dev/null
  swapon "$BASE/swapfile"
  grep -q "$BASE/swapfile" /etc/fstab || echo "$BASE/swapfile none swap sw 0 0" >>/etc/fstab
  ok "Swap de 4 GB creada en $BASE/swapfile (RAM: ${RAM_MB} MB)"
else
  ok "RAM: ${RAM_MB} MB; no hace falta crear swap"
fi

# ===================================================================================== 3. docker
paso "3/9 · Docker"
if ! command -v docker >/dev/null; then
  install -m 0755 -d /etc/apt/keyrings
  curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
  chmod a+r /etc/apt/keyrings/docker.asc
  echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" \
    >/etc/apt/sources.list.d/docker.list
  apt-get update -qq
  apt-get -y -qq install docker-ce docker-ce-cli containerd.io docker-buildx-plugin >/dev/null
fi
systemctl enable --now docker >/dev/null 2>&1 || true
ok "$(docker --version)"

# ===================================================================================== 4. código
paso "4/9 · Código ($REPO, rama $RAMA)"
mkdir -p ~/.ssh && chmod 700 ~/.ssh
grep -q '^github.com ' ~/.ssh/known_hosts 2>/dev/null || ssh-keyscan -t ed25519,rsa github.com >>~/.ssh/known_hosts 2>/dev/null
git ls-remote --exit-code --heads "$REPO" "$RAMA" >/dev/null 2>&1 ||
  falla "No se puede leer $REPO (rama $RAMA) por SSH. Revisá que la clave pública de root (~/.ssh/*.pub) esté autorizada en GitHub."
if [ -d "$CODIGO/.git" ]; then
  git -C "$CODIGO" fetch -q origin
  git -C "$CODIGO" checkout -q "$RAMA"
  git -C "$CODIGO" pull -q --ff-only origin "$RAMA"
else
  git clone -q -b "$RAMA" "$REPO" "$CODIGO"
fi
ok "Código en $CODIGO · $(git -C "$CODIGO" log --oneline -1)"

# ===================================================================================== 5. secretos
paso "5/9 · Contraseñas internas"
if [ -f "$SECRETOS" ]; then
  # shellcheck source=/dev/null
  source "$SECRETOS"
  ok "Se reutilizan las de $SECRETOS (los volúmenes ya las usan)"
else
  MYSQL_PASS=$(openssl rand -hex 16)
  RABBIT_PASS=$(openssl rand -hex 16)
  AUTH_CLAVE=$(openssl rand -hex 32)
  CLAVE_SERV=$(openssl rand -hex 32)
  GRAFANA_PASS=$(openssl rand -hex 12)
  {
    echo "# Contraseñas internas generadas por instalar-servidor.sh ($(date '+%d/%m/%Y %H:%M'))."
    for v in MYSQL_PASS RABBIT_PASS AUTH_CLAVE CLAVE_SERV GRAFANA_PASS; do guardar "$v"; done
  } >"$SECRETOS"
  chmod 600 "$SECRETOS"
  ok "Generadas y guardadas en $SECRETOS"
fi

# ===================================================================================== 6. configuración
paso "6/9 · Configuración en $SERVIDOR"

cat >"$ENVD/comun.env" <<EOF
TZ=$ZONA
RABBITMQ_HOST=rabbitmq
RABBITMQ_USER=donatrack
RABBITMQ_PASSWORD=$RABBIT_PASS
AUTH_JWKS_URL=http://authentication-service:8096/.well-known/jwks.json
DONACIONES_URL=http://donaciones-service:3224/donaciones-service
LOGISTICA_URL=http://logistica-service:8082/logistica-service
TRACING_HABILITADO=true
TRACING_PROBABILIDAD=1.0
ZIPKIN_URL=http://zipkin:9411/api/v2/spans
JAVA_TOOL_OPTIONS=-Xss512k
EOF

cat >"$ENVD/authentication.env" <<EOF
AUTHENTICATION_DB_URL=jdbc:mysql://mysql:3306/authentication_db?createDatabaseIfNotExist=true&serverTimezone=$ZONA
AUTHENTICATION_DB_USER=root
AUTHENTICATION_DB_PASSWORD=$MYSQL_PASS
ADMIN_EMAIL=$ADMIN_EMAIL
ADMIN_PASSWORD=$ADMIN_PASSWORD
AUTH_CLAVE_INTERNA=$AUTH_CLAVE
EOF

cat >"$ENVD/donaciones.env" <<EOF
DONACIONES_DB_URL=jdbc:mysql://mysql:3306/donaciones_db?createDatabaseIfNotExist=true&serverTimezone=$ZONA
DONACIONES_DB_USER=root
DONACIONES_DB_PASSWORD=$MYSQL_PASS
CLAVE_INTERNA_SERVICIOS=$CLAVE_SERV
EOF

{
  echo "MONGODB_URI=mongodb://mongodb:27017"
  echo "CLAVE_INTERNA_SERVICIOS=$CLAVE_SERV"
  echo "LOGISTICA_SEGUIMIENTO_URL=https://$DOMINIO/seguimiento/rutas"
  if [ -n "$ROUTE_API_KEY" ]; then
    echo "ROUTE_GENERATOR_API_KEY=$ROUTE_API_KEY"
    echo "ROUTE_GENERATOR_CLIENT_SECRET=$ROUTE_CLIENT_SECRET"
  fi
} >"$ENVD/logistica.env"

cat >"$ENVD/incentivos.env" <<EOF
INCENTIVOS_DB_URL=jdbc:mysql://mysql:3306/incentivos_db?createDatabaseIfNotExist=true&serverTimezone=$ZONA
INCENTIVOS_DB_USER=root
INCENTIVOS_DB_PASSWORD=$MYSQL_PASS
N8N_WEBHOOK_URL=http://n8n:5678/webhook/insignia-obtenida
EOF

{
  echo "NOTIFICACIONES_DB_URL=jdbc:mysql://mysql:3306/notificaciones?createDatabaseIfNotExist=true&serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false"
  echo "NOTIFICACIONES_DB_USER=root"
  echo "NOTIFICACIONES_DB_PASSWORD=$MYSQL_PASS"
  echo "SSR_URL_INGRESO=https://$DOMINIO/ingresar"
  echo "NOTIF_CREDENCIALES_MAX_POR_IMPORTACION=$CREDENCIALES_MAX"
  echo "NOTIF_REINTENTOS_ESPERA=PT10S"
  if [ -n "$MAIL_USERNAME" ]; then
    echo "MAIL_USERNAME=$MAIL_USERNAME"
    echo "MAIL_APP_PASSWORD=$MAIL_APP_PASSWORD"
  fi
  if [ -n "$TWILIO_ACCOUNT_SID" ]; then
    echo "TWILIO_ACCOUNT_SID=$TWILIO_ACCOUNT_SID"
    echo "TWILIO_AUTH_TOKEN=$TWILIO_AUTH_TOKEN"
    [ -n "$TWILIO_SMS_FROM" ] && echo "TWILIO_SMS_FROM=$TWILIO_SMS_FROM"
    echo "TWILIO_WHATSAPP_FROM=+14155238886"
  fi
} >"$ENVD/notificaciones.env"

cat >"$ENVD/ssr.env" <<EOF
AUTH_URL=http://authentication-service:8096
INCENTIVOS_URL=http://incentivos-service:8080/incentives-service
NOTIFICACIONES_URL=http://notificaciones-service:8085/api/v1
AUTH_CLAVE_INTERNA=$AUTH_CLAVE
SSR_FOTOS_DIR=/app/data/fotos
SSR_CONTACTO_EMAIL=$CONTACTO_EMAIL
FORWARD_HEADERS=native
EOF
chmod 600 "$ENVD"/*.env
ok "Variables de los servicios en $ENVD"

# --- nginx: sitio principal + consolas en subdominios, detrás de Cloudflare
cat >"$SERVIDOR/nginx/nginx.conf" <<'EOF'
worker_processes auto;
events { worker_connections 1024; }

http {
    include       /etc/nginx/mime.types;
    server_tokens off;
    client_max_body_size 12m;

    # Detrás de Cloudflare: la IP real del visitante viene en CF-Connecting-IP (https://www.cloudflare.com/ips)
    set_real_ip_from 173.245.48.0/20;
    set_real_ip_from 103.21.244.0/22;
    set_real_ip_from 103.22.200.0/22;
    set_real_ip_from 103.31.4.0/22;
    set_real_ip_from 141.101.64.0/18;
    set_real_ip_from 108.162.192.0/18;
    set_real_ip_from 190.93.240.0/20;
    set_real_ip_from 188.114.96.0/20;
    set_real_ip_from 197.234.240.0/22;
    set_real_ip_from 198.41.128.0/17;
    set_real_ip_from 162.158.0.0/15;
    set_real_ip_from 104.16.0.0/13;
    set_real_ip_from 104.24.0.0/14;
    set_real_ip_from 172.64.0.0/13;
    set_real_ip_from 131.0.72.0/22;
    set_real_ip_from 2400:cb00::/32;
    set_real_ip_from 2606:4700::/32;
    set_real_ip_from 2803:f800::/32;
    set_real_ip_from 2405:b500::/32;
    set_real_ip_from 2405:8100::/32;
    set_real_ip_from 2a06:98c0::/29;
    set_real_ip_from 2c0f:f248::/32;
    real_ip_header CF-Connecting-IP;

    # El visitante entró por HTTPS (en Cloudflare) aunque a nginx le llegue HTTP
    map $http_x_forwarded_proto $proto_original {
        default $http_x_forwarded_proto;
        ""      $scheme;
    }

    # Rate limiting por IP del visitante
    limit_req_zone $binary_remote_addr zone=sitio:10m   rate=20r/s;
    limit_req_zone $binary_remote_addr zone=ingreso:10m rate=10r/m;
    limit_req_zone $binary_remote_addr zone=graphql:10m rate=5r/s;
    limit_conn_zone $binary_remote_addr zone=conexiones:10m;
    limit_req_status  429;
    limit_conn_status 429;

    access_log /dev/stdout;
    error_log  /dev/stderr warn;

    # DNS interno de Docker: los nombres se resuelven en cada request
    resolver 127.0.0.11 valid=10s;

    # ---------------- Sitio principal
    server {
        listen 80 default_server;
        limit_conn conexiones 30;

        proxy_set_header Host              $host;
        proxy_set_header X-Real-IP         $remote_addr;
        proxy_set_header X-Forwarded-For   $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $proto_original;
        proxy_read_timeout 60s;

        location = /salud-gateway { access_log off; return 200 "ok\n"; }

        location ~ /actuator { return 404; }

        location ~ ^/(ingresar|registro) {
            limit_req zone=ingreso burst=5 nodelay;
            set $ssr http://ssr:8090;
            proxy_pass $ssr;
        }

        location = /donaciones-service/graphql {
            limit_req zone=graphql burst=10 nodelay;
            set $donaciones http://donaciones-service:3224;
            proxy_pass $donaciones;
        }

        location = /logistica-service/plan-route/callback {
            limit_req zone=sitio burst=20 nodelay;
            set $logistica http://logistica-service:8082;
            proxy_pass $logistica;
        }

        location / {
            limit_req zone=sitio burst=40 nodelay;
            set $ssr http://ssr:8090;
            proxy_pass $ssr;
        }
    }

    # ---------------- Grafana
    server {
        listen 80;
        server_name __GRAFANA__;
        location / {
            limit_req zone=sitio burst=40 nodelay;
            set $destino http://grafana:3000;
            proxy_pass $destino;
            proxy_set_header Host              $host;
            proxy_set_header X-Real-IP         $remote_addr;
            proxy_set_header X-Forwarded-For   $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $proto_original;
            proxy_http_version 1.1;
            proxy_set_header Upgrade    $http_upgrade;
            proxy_set_header Connection "upgrade";
        }
    }

    # ---------------- n8n
    server {
        listen 80;
        server_name __N8N__;
        location / {
            limit_req zone=sitio burst=40 nodelay;
            set $destino http://n8n:5678;
            proxy_pass $destino;
            proxy_set_header Host              $host;
            proxy_set_header X-Real-IP         $remote_addr;
            proxy_set_header X-Forwarded-For   $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $proto_original;
            proxy_http_version 1.1;
            proxy_set_header Upgrade    $http_upgrade;
            proxy_set_header Connection "upgrade";
            proxy_buffering off;
        }
    }

    # ---------------- RabbitMQ (consola)
    server {
        listen 80;
        server_name __RABBIT__;
        location / {
            limit_req zone=sitio burst=40 nodelay;
            set $destino http://rabbitmq:15672;
            proxy_pass $destino;
            proxy_set_header Host              $host;
            proxy_set_header X-Real-IP         $remote_addr;
            proxy_set_header X-Forwarded-For   $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $proto_original;
        }
    }
}
EOF
sed -i -e "s/__GRAFANA__/$GRAFANA_HOST/" -e "s/__N8N__/$N8N_HOST/" -e "s/__RABBIT__/$RABBIT_HOST/" "$SERVIDOR/nginx/nginx.conf"

# --- Prometheus: métricas de los 6 servicios y alertas
cat >"$SERVIDOR/prometheus/prometheus.yml" <<'EOF'
global:
  scrape_interval: 15s
  evaluation_interval: 15s

rule_files:
  - /etc/prometheus/alertas.yml

scrape_configs:
  - job_name: donatrack
    metrics_path: /actuator/prometheus
    static_configs:
      - targets:
          - authentication-service:8096
          - donaciones-service:3224
          - logistica-service:8082
          - incentivos-service:8080
          - notificaciones-service:8085
          - ssr:8090
EOF

cat >"$SERVIDOR/prometheus/alertas.yml" <<'EOF'
groups:
  - name: donatrack
    rules:
      - alert: ServicioCaido
        expr: up{job="donatrack"} == 0
        for: 1m
        annotations:
          resumen: "{{ $labels.instance }} no responde hace más de 1 minuto"

      - alert: MuchosErrores5xx
        expr: |
          sum by (application) (rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
            / sum by (application) (rate(http_server_requests_seconds_count[5m])) > 0.05
        for: 5m
        annotations:
          resumen: "{{ $labels.application }}: más del 5 % de las requests terminan en error"

      - alert: RespuestasLentas
        expr: histogram_quantile(0.95, sum by (application, le) (rate(http_server_requests_seconds_bucket[5m]))) > 2
        for: 10m
        annotations:
          resumen: "{{ $labels.application }}: el 5 % más lento tarda más de 2 s"

      - alert: MemoriaJvmAlta
        expr: sum by (application) (jvm_memory_used_bytes{area="heap"}) / sum by (application) (jvm_memory_max_bytes{area="heap"}) > 0.9
        for: 10m
        annotations:
          resumen: "{{ $labels.application }}: memoria de la JVM por encima del 90 %"
EOF

# --- Promtail: los logs de todos los contenedores a Loki, con la etiqueta "servicio"
cat >"$SERVIDOR/promtail/promtail.yml" <<'EOF'
server:
  http_listen_port: 9080
positions:
  filename: /tmp/positions.yaml
clients:
  - url: http://loki:3100/loki/api/v1/push
scrape_configs:
  - job_name: contenedores
    docker_sd_configs:
      - host: unix:///var/run/docker.sock
        refresh_interval: 10s
    relabel_configs:
      - source_labels: ["__meta_docker_container_name"]
        regex: "/(.*)"
        target_label: servicio
EOF
ok "nginx, Prometheus y Promtail configurados"

# ===================================================================================== 7. infraestructura
paso "7/9 · Infraestructura (red, MySQL, MongoDB, RabbitMQ, Zipkin, n8n)"
docker network inspect "$RED" >/dev/null 2>&1 || docker network create "$RED" >/dev/null
for v in donatrack-mysql donatrack-mongo donatrack-rabbitmq donatrack-n8n donatrack-fotos \
         donatrack-prometheus donatrack-loki donatrack-grafana; do
  docker volume create "$v" >/dev/null
done

# shellcheck disable=SC2016  # $MYSQL_ROOT_PASSWORD lo expande el shell del contenedor, no este
recrear mysql --network "$RED" --restart unless-stopped \
  -e MYSQL_ROOT_PASSWORD="$MYSQL_PASS" -e TZ="$ZONA" \
  -v donatrack-mysql:/var/lib/mysql \
  --health-cmd 'mysqladmin ping -h localhost -p"$MYSQL_ROOT_PASSWORD"' --health-interval 10s --health-retries 10 \
  mysql:8.4

recrear mongodb --network "$RED" --restart unless-stopped \
  -v donatrack-mongo:/data/db \
  --health-cmd "mongosh --quiet --eval 'db.adminCommand(\"ping\")'" --health-interval 10s --health-retries 10 \
  mongo:7

recrear rabbitmq --network "$RED" --restart unless-stopped \
  -e RABBITMQ_DEFAULT_USER=donatrack -e RABBITMQ_DEFAULT_PASS="$RABBIT_PASS" \
  -p 127.0.0.1:15672:15672 \
  -v donatrack-rabbitmq:/var/lib/rabbitmq \
  --health-cmd "rabbitmq-diagnostics -q ping" --health-interval 10s --health-retries 10 \
  rabbitmq:3.13-management

recrear zipkin --network "$RED" --restart unless-stopped -p 127.0.0.1:9411:9411 openzipkin/zipkin:3

recrear n8n --network "$RED" --restart unless-stopped \
  -e GENERIC_TIMEZONE="$ZONA" -e TZ="$ZONA" \
  -e N8N_HOST="$N8N_HOST" -e N8N_PROTOCOL=https -e N8N_PROXY_HOPS=1 -e WEBHOOK_URL="https://$N8N_HOST/" \
  -p 127.0.0.1:5678:5678 \
  -v donatrack-n8n:/home/node/.n8n \
  n8nio/n8n

esperar_sano mysql 240
esperar_sano mongodb 180
esperar_sano rabbitmq 180

# ===================================================================================== 8. servicios
paso "8/9 · Compilación y arranque de los 6 servicios (la primera vez tarda varios minutos)"
for s in authentication-service donaciones-service logistica-service incentivos-service notificaciones-service ssr; do
  printf '  … compilando %s ' "$s"
  inicio=$(date +%s)
  if docker build -f "$CODIGO/$s/Dockerfile" -t "donatrack/$s" "$CODIGO" >"$LOGS/build-$s.log" 2>&1; then
    printf '%s(%s s)%s\n' "$VERDE" "$(( $(date +%s) - inicio ))" "$NORMAL"
  else
    printf '%s(error)%s\n' "$ROJO" "$NORMAL"
    tail -30 "$LOGS/build-$s.log" | sed 's/^/      /'
    falla "No compiló $s. Log completo: $LOGS/build-$s.log"
  fi
done

COMUNES=(--network "$RED" --restart unless-stopped --env-file "$ENVD/comun.env"
         --label autoheal=true --log-opt max-size=10m --log-opt max-file=3)

# Autenticación primero: los demás validan los tokens contra ella
recrear authentication-service "${COMUNES[@]}" --env-file "$ENVD/authentication.env" donatrack/authentication-service
esperar_sano authentication-service 300

recrear donaciones-service     "${COMUNES[@]}" --env-file "$ENVD/donaciones.env"     donatrack/donaciones-service
recrear logistica-service      "${COMUNES[@]}" --env-file "$ENVD/logistica.env"      donatrack/logistica-service
recrear incentivos-service     "${COMUNES[@]}" --env-file "$ENVD/incentivos.env"     donatrack/incentivos-service
recrear notificaciones-service "${COMUNES[@]}" --env-file "$ENVD/notificaciones.env" donatrack/notificaciones-service
for s in donaciones-service logistica-service incentivos-service notificaciones-service; do esperar_sano "$s" 300; done

recrear ssr "${COMUNES[@]}" --env-file "$ENVD/ssr.env" -v donatrack-fotos:/app/data donatrack/ssr
esperar_sano ssr 300

# --- gateway
recrear gateway --network "$RED" --restart unless-stopped -p 80:80 \
  -v "$SERVIDOR/nginx/nginx.conf:/etc/nginx/nginx.conf:ro" \
  --label autoheal=true \
  --health-cmd "wget -qO- http://127.0.0.1/salud-gateway || exit 1" --health-interval 15s \
  nginx:1.27-alpine
esperar_sano gateway 60
docker exec gateway nginx -t >/dev/null 2>&1 && ok "nginx: configuración válida" || aviso "nginx -t falló: docker exec gateway nginx -t"

# ===================================================================================== 9. observabilidad
paso "9/9 · Observabilidad y recuperación automática (Prometheus, Loki, Promtail, Grafana, autoheal)"
recrear prometheus --network "$RED" --restart unless-stopped -p 127.0.0.1:9090:9090 \
  -v "$SERVIDOR/prometheus:/etc/prometheus:ro" -v donatrack-prometheus:/prometheus \
  prom/prometheus:v2.54.1

recrear loki --network "$RED" --restart unless-stopped -v donatrack-loki:/loki \
  grafana/loki:3.1.1 -config.file=/etc/loki/local-config.yaml

recrear promtail --network "$RED" --restart unless-stopped \
  -v "$SERVIDOR/promtail/promtail.yml:/etc/promtail/promtail.yml:ro" \
  -v /var/run/docker.sock:/var/run/docker.sock:ro \
  grafana/promtail:3.1.1 -config.file=/etc/promtail/promtail.yml

recrear autoheal --restart unless-stopped \
  -e AUTOHEAL_CONTAINER_LABEL=autoheal -e AUTOHEAL_INTERVAL=10 -e AUTOHEAL_START_PERIOD=120 \
  -v /var/run/docker.sock:/var/run/docker.sock \
  willfarrell/autoheal:1.2.0

# Grafana con las fuentes de datos (Prometheus, Loki, Zipkin) y los dashboards del repositorio ya cargados
recrear grafana --network "$RED" --restart unless-stopped \
  -e GF_SECURITY_ADMIN_USER=admin -e GF_SECURITY_ADMIN_PASSWORD="$GRAFANA_PASS" \
  -e GF_USERS_ALLOW_SIGN_UP=false -e GF_SERVER_ROOT_URL="https://$GRAFANA_HOST" \
  -p 127.0.0.1:3000:3000 \
  -v "$CODIGO/deploy/grafana/provisioning:/etc/grafana/provisioning:ro" \
  -v "$CODIGO/deploy/grafana/dashboards:/var/lib/grafana/dashboards:ro" \
  -v donatrack-grafana:/var/lib/grafana \
  grafana/grafana:11.2.0
for s in prometheus loki promtail autoheal grafana; do esperar_sano "$s" 120; done

# --- depósito (si se indicó y todavía no existe)
if [ -n "$DEPOSITO_DIRECCION" ]; then
  codigo=$(docker exec ssr curl -s -o /dev/null -w '%{http_code}' http://logistica-service:8082/logistica-service/deposito || echo 000)
  if [ "$codigo" = "200" ]; then
    ok "El depósito ya estaba cargado"
  else
    cuerpo=$(printf '{"direccion":"%s","latitud":%s,"longitud":%s}' "$DEPOSITO_DIRECCION" "$DEPOSITO_LAT" "$DEPOSITO_LON")
    codigo=$(docker exec ssr curl -s -o /dev/null -w '%{http_code}' -X POST \
      http://logistica-service:8082/logistica-service/deposito -H 'Content-Type: application/json' -d "$cuerpo" || echo 000)
    if [ "$codigo" = "201" ] || [ "$codigo" = "200" ]; then ok "Depósito cargado: $DEPOSITO_DIRECCION"; else aviso "No se pudo cargar el depósito (HTTP $codigo)"; fi
  fi
fi

# ===================================================================================== resumen
CLAVE_PLANIFICADOR=$ROUTE_API_KEY
if [ -z "$CLAVE_PLANIFICADOR" ]; then
  CLAVE_PLANIFICADOR=$(grep -oP 'ROUTE_GENERATOR_API_KEY:\K[^}]+' "$CODIGO/logistica-service/src/main/resources/application.properties" 2>/dev/null || true)
fi
IP=$(curl -s --max-time 5 https://api.ipify.org || hostname -I | awk '{print $1}')
echo
echo "${NEGRITA}====================================================================================${NORMAL}"
echo "${NEGRITA} DonaTrack instalado${NORMAL}"
echo "${NEGRITA}====================================================================================${NORMAL}"
docker ps --format 'table {{.Names}}\t{{.Status}}' | sed 's/^/  /'
if [ "${#SERVICIOS_CAIDOS[@]}" -gt 0 ]; then
  echo
  aviso "No quedaron sanos: ${SERVICIOS_CAIDOS[*]}. Revisá con: docker logs --tail=100 <nombre>"
fi
cat <<EOF

${NEGRITA}Direcciones (cuando Cloudflare esté configurado)${NORMAL}
  Sitio      https://$DOMINIO
  Grafana    https://$GRAFANA_HOST      usuario admin / $GRAFANA_PASS
  n8n        https://$N8N_HOST          la primera vez pide crear la cuenta de dueño
  RabbitMQ   https://$RABBIT_HOST       usuario donatrack / $RABBIT_PASS

${NEGRITA}Administradora del sitio${NORMAL}
  $ADMIN_EMAIL / $ADMIN_PASSWORD

${NEGRITA}Archivos${NORMAL}
  Respuestas:            $RESPUESTAS
  Contraseñas internas:  $SECRETOS
  Variables:             $ENVD/*.env
  Logs de compilación:   $LOGS

${NEGRITA}Falta hacer a mano en Cloudflare${NORMAL}
  1. DNS → Add record, cuatro registros tipo A hacia $IP, con la nube naranja (Proxied):
       ${DOMINIO}
       ${GRAFANA_HOST}
       ${N8N_HOST}
       ${RABBIT_HOST}
  2. SSL/TLS → Overview: modo Flexible.
  3. SSL/TLS → Edge Certificates: activar Always Use HTTPS.
  4. Security → Bots: apagar Bot Fight Mode (si no, bloquea al planificador de rutas).
  5. Recomendado: Zero Trust → Access → Self-hosted app para $GRAFANA_HOST, $N8N_HOST y $RABBIT_HOST.

${NEGRITA}Después de Cloudflare${NORMAL}
  - Registrar el callback del planificador (una sola vez):
      curl -s -X PATCH https://api-ddsi-route-generator.dds.apps.disilab.ar/api/v1/groups/me \\
        -H "Authorization: Bearer ${CLAVE_PLANIFICADOR:-<API_KEY>}" -H "Content-Type: application/json" \\
        -d '{"callbackUrl":"https://$DOMINIO/logistica-service/plan-route/callback"}'
  - n8n: importar incentivos-service/n8n/difusion-insignias.json y cargar la credencial de Telegram.
  - Sacar un snapshot del servidor con todo funcionando.
EOF

echo
preguntar REGISTRAR "¿Ya están los registros DNS en Cloudflare? ¿Registro ahora el callback del planificador? (s/n)" "n"
if [ "$REGISTRAR" = "s" ]; then
  if [ -z "$CLAVE_PLANIFICADOR" ]; then
    aviso "No hay API key del planificador: registralo después con el comando de arriba."
  else
    respuesta=$(curl -s --max-time 20 -X PATCH https://api-ddsi-route-generator.dds.apps.disilab.ar/api/v1/groups/me \
      -H "Authorization: Bearer $CLAVE_PLANIFICADOR" -H "Content-Type: application/json" \
      -d "{\"callbackUrl\":\"https://$DOMINIO/logistica-service/plan-route/callback\"}" || true)
    echo "  Respuesta del planificador: ${respuesta:-sin respuesta}"
    case "$respuesta" in
      *callbackUrl*https*) ok "Callback registrado" ;;
      *) aviso "Revisá la respuesta: el dominio tiene que responder por HTTPS a través de Cloudflare." ;;
    esac
  fi
fi
echo
ok "Listo."
