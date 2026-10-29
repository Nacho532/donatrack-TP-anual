package ar.edu.utn.frba.ddsi.ssr.dto.request;

/** Cuerpo de POST /camiones y PUT /camiones/{id} de logistica-service. */
public record CamionRequest(String patente, Double capacidadVolumen, Double altura, Double capacidadCarga) {
}
