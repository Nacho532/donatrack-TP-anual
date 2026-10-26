package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Categoría tal como la devuelve donaciones-service.
 *
 * @param requiereEstado al donar hay que indicar si el bien es nuevo o usado (mobiliario, vestimenta)
 * @param esPerecedero   al donar hay que indicar la fecha de vencimiento (alimentos)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CategoriaRespuesta(Long id, String nombre, String descripcion, boolean requiereEstado, boolean esPerecedero) {
}
