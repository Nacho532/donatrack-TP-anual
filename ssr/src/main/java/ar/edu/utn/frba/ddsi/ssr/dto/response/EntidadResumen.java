package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Entidad del listado para donantes (GET /entidades-beneficiarias/resumen de donaciones-service). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EntidadResumen(Long id, String razonSocial, String direccion, long necesidadesActivas) {
}
