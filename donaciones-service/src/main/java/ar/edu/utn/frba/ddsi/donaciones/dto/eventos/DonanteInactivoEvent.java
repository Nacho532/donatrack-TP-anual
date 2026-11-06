package ar.edu.utn.frba.ddsi.donaciones.dto.eventos;

/** Un donante lleva más de 20 días sin donar (routing key donaciones.donante.inactivo). */
public record DonanteInactivoEvent(Long donanteId) {}
