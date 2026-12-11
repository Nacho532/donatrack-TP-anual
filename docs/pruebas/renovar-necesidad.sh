#!/usr/bin/env bash
# Fuerza el fin del período de una necesidad recurrente (flujo 7 de las pruebas finales), para no esperar
# una semana: le pone como vencimiento "hace un minuto" y espera a que RenovacionNecesidadesScheduler
# (corre cada minuto) la renueve. Se ejecuta en el servidor.
#
# Uso:
#   bash renovar-necesidad.sh              lista las necesidades recurrentes
#   bash renovar-necesidad.sh <id>         renueva esa necesidad y muestra cómo quedó
#
# En la compu local (docker compose):  MYSQL_CONTAINER=deploy-mysql-1 bash renovar-necesidad.sh ...
set -euo pipefail
export MSYS_NO_PATHCONV=1   # Git Bash en Windows: no tocar las rutas que van al contenedor

CONTENEDOR=${MYSQL_CONTAINER:-mysql}
ESPERA_MAX=${ESPERA_MAX:-90}

sql() { # ejecuta una consulta en donaciones_db; la contraseña la toma del propio contenedor
  docker exec "$CONTENEDOR" sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot donaciones_db "$@"' _ "$@"
}

ESTADO_SQL="select n.id, e.razon_social entidad, s.nombre producto, n.estado,
  concat(trim(trailing '.00' from n.cant_recibida_valor), '/', trim(trailing '.00' from n.cant_requerida_valor)) recibido,
  date_format(n.fecha_vencimiento, '%d/%m %H:%i') vence, n.periodicidad
  from necesidad n join entidad_beneficiaria e on e.id = n.entidad_id join subcategoria s on s.id = n.subcategoria_id"

if [ $# -eq 0 ]; then
  echo "Necesidades recurrentes:"
  sql -t -e "$ESTADO_SQL where n.tipo = 'RECURRENTE' order by n.id"
  echo "Para renovar una: bash $0 <id>"
  exit 0
fi

ID=$1
case "$ID" in ''|*[!0-9]*) echo "El id tiene que ser un número." >&2; exit 1 ;; esac

TIPO=$(sql -N -e "select tipo from necesidad where id = $ID")
if [ -z "$TIPO" ]; then echo "No existe la necesidad $ID." >&2; exit 1; fi
if [ "$TIPO" != "RECURRENTE" ]; then
  echo "La necesidad $ID es $TIPO: solo las recurrentes se renuevan. No se cambió nada." >&2; exit 1
fi

mostrar() { sql -N -e "$ESTADO_SQL where n.id = $ID" | awk -F'\t' '{printf "  #%s %s - %s: %s %s, vence %s (%s)\n", $1, $2, $3, $4, $5, $6, $7}'; }

echo "Antes:"; mostrar
VENCE_ANTES=$(sql -N -e "select fecha_vencimiento from necesidad where id = $ID")
sql -e "update necesidad set fecha_vencimiento = now() - interval 1 minute where id = $ID"
echo "Período terminado. Esperando la renovación (corre cada minuto)..."

for ((t = 0; t < ESPERA_MAX; t += 5)); do
  sleep 5
  if [ "$(sql -N -e "select fecha_vencimiento > now() from necesidad where id = $ID")" = "1" ]; then
    echo "Renovada:"; mostrar
    exit 0
  fi
done

echo "No se renovó en ${ESPERA_MAX}s. Revisá los logs de donaciones-service (RenovacionNecesidadesScheduler)." >&2
echo "El vencimiento quedó en el pasado; antes era $VENCE_ANTES." >&2
exit 1
