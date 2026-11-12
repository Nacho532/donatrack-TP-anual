package ar.edu.utn.frba.ddsi.donaciones.dto.eventos;

import java.util.UUID;

/** auth.cuenta-interna.eliminada: baja de una cuenta ADMIN o CHOFER. */
public record CuentaInternaEliminadaEvent(UUID usuarioId, String rol) {}
