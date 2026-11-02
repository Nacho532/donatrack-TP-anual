package ar.edu.utn.frba.ddsi.incentivos.eventos;

/** Evento incentivos.categoria.cambiada: notificaciones-service le avisa al donante. */
public record CategoriaCambiadaEvent(
        Long donanteId,
        String nombreDonante,
        String categoriaAnterior,
        String categoriaNueva,
        String fechaHora
) {}
