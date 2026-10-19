package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;

public record BienResumidoDTO(
        String descripcion,
        double cantidad,
        UnidadMedida unidad
) {}
