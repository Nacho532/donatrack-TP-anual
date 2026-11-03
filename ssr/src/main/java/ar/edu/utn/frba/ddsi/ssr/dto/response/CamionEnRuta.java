package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

/**
 * Camión con una ruta iniciada (GET /rutas/activas de logistica-service): última ubicación reportada por su GPS,
 * avance sobre la ruta y un resumen de las entregas. También es lo que devuelve /admin/flota al refresco del mapa.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CamionEnRuta(
        String rutaId,
        String patente,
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
}
