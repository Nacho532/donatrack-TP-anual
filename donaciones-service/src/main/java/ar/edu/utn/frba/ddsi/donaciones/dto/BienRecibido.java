package ar.edu.utn.frba.ddsi.donaciones.dto;

import java.time.LocalDate;

public record BienRecibido(
        String descripcion,
        Double cantidad,
        String unidadMedida,
        Long subcategoriaId,     // ID de la subcategoría seleccionada
        LocalDate fechaVencimiento, // Opcional: obligatorio solo si es perecedero
        Boolean esNuevo          // Opcional: obligatorio solo si requiere estado de uso
) {}
