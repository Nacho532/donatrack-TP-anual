package ar.edu.utn.frba.ddsi.ssr.dto.request;

/** Cuerpo de POST/PUT /categorias/{id}/subcategorias de donaciones-service. */
public record SubcategoriaRequest(String nombre, String descripcion) {
}
