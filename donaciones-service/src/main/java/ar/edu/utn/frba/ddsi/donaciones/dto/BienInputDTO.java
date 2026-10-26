package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;

import java.time.LocalDate;

public record BienInputDTO(
        String descripcion,
        Long subcategoriaId, // Referencia al ID de la Subcategoría normalizada
        double cantidad,
        UnidadMedida unidad,
        LocalDate fechaVencimiento, // Opcional (Alimentos)
        Boolean esNuevo,            // Opcional (Mobiliario/Ropa)
        FotoInputDTO foto           // Opcional: referencia a la foto que guardó el SSR
) {
}
