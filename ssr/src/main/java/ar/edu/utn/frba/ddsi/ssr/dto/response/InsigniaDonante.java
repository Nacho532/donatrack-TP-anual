package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

/** Insignia obtenida por el donante (GET /donantes/{id}/insignias de incentivos-service), visible u oculta. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record InsigniaDonante(Long id, String nombre, String descripcion, LocalDateTime obtenidaEn, boolean visible) {
}
