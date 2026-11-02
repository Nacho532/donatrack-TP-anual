package ar.edu.utn.frba.ddsi.incentivos.observers;

import java.time.LocalDateTime;

public record CambioDeCategoria(
        Long donanteId,
        String nombreDonante,
        String categoriaAnterior,
        String categoriaNueva,
        LocalDateTime fecha
) {}
