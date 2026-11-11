package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

/**
 * Una entrega en traslado hacia la entidad, con el camión que la lleva (GET /rutas/entidades/{id}/activas de
 * logistica-service): última ubicación del GPS, avance de la ruta y cuántas paradas faltan antes. También es lo que
 * devuelve /entidad/seguimiento/datos al refresco del mapa, con el {@code resumen} ya armado.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EntregaEnCamino(
        String rutaId,
        String entregaId,
        String patente,
        String carga,
        String destino,
        long paradasAntes,
        int avancePorcentaje,
        Double latitud,
        Double longitud,
        Double velocidad,
        LocalDateTime ultimaActualizacion,
        String resumen
) {

    public boolean tieneUbicacion() {
        return latitud != null && longitud != null;
    }

    /** Para el donante (P16): qué lleva y cuántas paradas faltan antes de entregar su donación. */
    public EntregaEnCamino conResumenParaDonante() {
        String falta = paradasAntes == 0 ? "Es la próxima parada"
                : paradasAntes == 1 ? "1 parada antes" : paradasAntes + " paradas antes";
        String texto = (carga == null || carga.isBlank() ? "" : "Lleva " + carga + " · ") + falta;
        return new EntregaEnCamino(rutaId, entregaId, patente, carga, destino, paradasAntes, avancePorcentaje,
                latitud, longitud, velocidad, ultimaActualizacion, texto);
    }

    /** La misma entrega con el texto que se muestra: qué lleva y cuánto falta. */
    public EntregaEnCamino conResumen() {
        String falta = paradasAntes == 0 ? "La próxima parada es tu entidad"
                : paradasAntes == 1 ? "1 parada antes de tu entidad" : paradasAntes + " paradas antes de tu entidad";
        String texto = (carga == null || carga.isBlank() ? "" : "Lleva " + carga + " · ") + falta;
        return new EntregaEnCamino(rutaId, entregaId, patente, carga, destino, paradasAntes, avancePorcentaje,
                latitud, longitud, velocidad, ultimaActualizacion, texto);
    }
}
