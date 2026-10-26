package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Subcategoría de donaciones-service (la categoría a la que pertenece viene en la ruta y se ignora). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SubcategoriaRespuesta(Long id, String nombre, String descripcion) {
}
