#!/usr/bin/env bash
# Simula el GPS de un camión con una ruta en curso (flujo 6 de las pruebas finales).
# Manda una posición cada N segundos sobre la recta entre dos puntos, como haría el GPS real
# con POST /logistica-service/camiones/{id}/ubicaciones. Se ejecuta en el servidor.
#
# Uso:
#   bash simular-gps.sh <camionId> <latOrigen> <lonOrigen> <latDestino> <lonDestino> [pasos] [segundos]
#
#   camionId   el id del camión: está en la dirección de /admin/camiones/{id}/editar
#   origen     normalmente el depósito; destino, las coordenadas de la entidad de la parada
#   pasos      cuántos tramos (20 por defecto); segundos, la espera entre reportes (10 por defecto)
#
# El mapa del donante y de la entidad se refresca cada 15 segundos.
set -euo pipefail
export LC_ALL=C   # punto decimal en las coordenadas, sin importar el idioma del servidor

if [ $# -lt 5 ]; then
  sed -n '2,13p' "$0"
  exit 1
fi

CAMION=$1
LAT0=$2
LON0=$3
LAT1=$4
LON1=$5
PASOS=${6:-20}
ESPERA=${7:-10}
URL="http://logistica-service:8082/logistica-service/camiones/${CAMION}/ubicaciones"

punto() { # interpola la coordenada a (origen) -> b (destino) en el paso i de n
  awk -v a="$1" -v b="$2" -v i="$3" -v n="$4" 'BEGIN { printf "%.6f", a + (b - a) * i / n }'
}

for i in $(seq 0 "$PASOS"); do
  LAT=$(punto "$LAT0" "$LAT1" "$i" "$PASOS")
  LON=$(punto "$LON0" "$LON1" "$i" "$PASOS")
  if [ "$i" -eq "$PASOS" ]; then VEL=0; else VEL=35; fi
  CODIGO=$(docker exec ssr curl -s -o /dev/null -w '%{http_code}' -X POST "$URL" \
    -H 'Content-Type: application/json' \
    -d "{\"latitud\":${LAT},\"longitud\":${LON},\"velocidad\":${VEL}}")
  echo "$(date +%H:%M:%S)  paso ${i}/${PASOS}  ${LAT},${LON}  ${VEL} km/h  -> HTTP ${CODIGO}"
  if [ "$CODIGO" = "409" ]; then
    echo "El camión no está en ruta: el chofer tiene que iniciar el recorrido antes." >&2
    exit 1
  fi
  if [ "$i" -lt "$PASOS" ]; then sleep "$ESPERA"; fi
done
echo "El camión llegó a destino."
