package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Donación asignada a la entidad que todavía no tiene ruta (GET /donaciones/entidades/{id}/pendientes de logística).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionPorEntregar(Long donacionId, String subcategoria, double cantidad) {}
