package ar.edu.utn.frba.ddsi.donaciones.dto;

import java.util.UUID;

/**
 * Respuesta de la baja de una entidad: el id de su cuenta en authentication-service (o null), para que quien
 * orquesta la baja (el SSR) también le quite el acceso. Solo se devuelve acá, a una persona administradora.
 */
public record EntidadEliminadaResponse(Long id, UUID usuarioId) {
}
