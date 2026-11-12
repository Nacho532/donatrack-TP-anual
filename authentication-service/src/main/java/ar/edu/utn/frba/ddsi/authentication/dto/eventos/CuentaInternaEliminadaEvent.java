package ar.edu.utn.frba.ddsi.authentication.dto.eventos;

import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;

import java.util.UUID;

/** Baja de una cuenta interna (routing key auth.cuenta-interna.eliminada): donaciones quita a la administradora. */
public record CuentaInternaEliminadaEvent(UUID usuarioId, Rol rol) {}
