package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDate;

public record BienRequest(
        String descripcion,
        Long subcategoriaId,
        double cantidad,
        String unidad,
        LocalDate fechaVencimiento,
        Boolean esNuevo
) {}
