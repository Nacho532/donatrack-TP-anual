package ar.edu.utn.frba.ddsi.incentivos.observers;

import java.time.LocalDateTime;

/** Datos de una misión recién cumplida (y de la insignia que otorgó, que lleva su nombre). */
public record MisionCumplida(
        Long donanteId,
        String nombreDonante,
        String mision,
        String descripcion,
        String categoria,
        LocalDateTime fecha
) {}
