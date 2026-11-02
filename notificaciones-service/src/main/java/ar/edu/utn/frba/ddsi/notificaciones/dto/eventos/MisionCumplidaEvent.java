package ar.edu.utn.frba.ddsi.notificaciones.dto.eventos;

/** Evento incentivos.mision.cumplida de incentivos-service. */
public record MisionCumplidaEvent(
    Long donanteId,
    String nombreDonante,
    String mision,
    String descripcion,
    String categoria,
    String fechaHora
) {}
