package ar.edu.utn.frba.ddsi.incentivos.eventos;

/** Evento incentivos.mision.cumplida: notificaciones-service le avisa al donante. */
public record MisionCumplidaEvent(
        Long donanteId,
        String nombreDonante,
        String mision,
        String descripcion,
        String categoria,
        String fechaHora
) {}
