package ar.edu.utn.frba.ddsi.donaciones.dto.eventos;

import java.util.UUID;

/** auth.cuenta-interna.creada: cuenta ADMIN o CHOFER dada de alta en P35. Acá solo interesan las ADMIN. */
public record CuentaInternaCreadaEvent(UUID usuarioId, String email, String rol, String nombre) {}
