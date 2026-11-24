package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.EstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.Periodicidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;

import java.time.LocalDateTime;

public record NecesidadResponse(
        Long id,
        Long entidadBeneficiariaId,
        String entidadBeneficiariaRazonSocial,
        Long subcategoriaId,
        String subcategoriaNombre,
        String descripcion,
        double cantidadRequerida,
        double cantidadRecibida,
        UnidadMedida unidad,
        TipoNecesidad tipo,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaVencimiento,
        EstadoNecesidad estado,
        Periodicidad periodicidad
) {
}