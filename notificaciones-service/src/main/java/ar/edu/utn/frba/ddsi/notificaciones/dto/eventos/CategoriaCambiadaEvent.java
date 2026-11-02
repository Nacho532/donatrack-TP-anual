package ar.edu.utn.frba.ddsi.notificaciones.dto.eventos;

/** Evento incentivos.categoria.cambiada de incentivos-service. */
public record CategoriaCambiadaEvent(
    Long donanteId,
    String nombreDonante,
    String categoriaAnterior,
    String categoriaNueva,
    String fechaHora
) {}
