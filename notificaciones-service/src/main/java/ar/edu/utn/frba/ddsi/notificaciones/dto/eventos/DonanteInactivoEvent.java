package ar.edu.utn.frba.ddsi.notificaciones.dto.eventos;

/** Evento donaciones.donante.inactivo de donaciones-service: más de 20 días sin donar. */
public record DonanteInactivoEvent(Long donanteId) {}
