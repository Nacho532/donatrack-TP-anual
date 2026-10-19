package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;

import java.time.LocalDateTime;

public record DatosRecibidosNecesidad(
        Long subcategoriaId,
        String descripcion,
        double cantidad,
        UnidadMedida unidad,
        TipoNecesidad tipo,
        LocalDateTime fechaVencimiento
) {
}
