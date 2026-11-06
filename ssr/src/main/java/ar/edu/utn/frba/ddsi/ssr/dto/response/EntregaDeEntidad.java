package ar.edu.utn.frba.ddsi.ssr.dto.response;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoEntrega;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

/** Entrega de una donación a la entidad (GET /entregas/entidades/{id} de logistica-service). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EntregaDeEntidad(
        String id,
        Donacion donacion,
        String direccionDestino,
        int orden,
        String patenteCamion,
        EstadoEntrega estado,
        LocalDateTime fechaEntrega,
        String justificacionFallo
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Donacion(Long donacionId, String subcategoria, double cantidad) {}
}
