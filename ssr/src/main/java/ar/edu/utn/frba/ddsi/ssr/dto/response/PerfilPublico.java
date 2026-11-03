package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Perfil público de un donante en incentivos-service (GET /donantes/{id}/publico): su categoría. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PerfilPublico(Long donanteId, String nombre, String categoria) {}
