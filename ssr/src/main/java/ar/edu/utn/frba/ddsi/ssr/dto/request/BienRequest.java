package ar.edu.utn.frba.ddsi.ssr.dto.request;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.UnidadMedida;

import java.time.LocalDate;

/** Bien tal como lo recibe POST /donaciones de donaciones-service (BienInputDTO). */
public record BienRequest(
        String descripcion,
        Long subcategoriaId,
        double cantidad,
        UnidadMedida unidad,
        LocalDate fechaVencimiento,
        Boolean esNuevo,
        FotoRequest foto      // opcional
) {
}
