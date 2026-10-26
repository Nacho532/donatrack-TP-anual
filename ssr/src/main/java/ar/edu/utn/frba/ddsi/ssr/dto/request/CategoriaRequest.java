package ar.edu.utn.frba.ddsi.ssr.dto.request;

/** Cuerpo de POST/PUT /categorias de donaciones-service. */
public record CategoriaRequest(String nombre, String descripcion, boolean requiereEstado, boolean esPerecedero) {
}
