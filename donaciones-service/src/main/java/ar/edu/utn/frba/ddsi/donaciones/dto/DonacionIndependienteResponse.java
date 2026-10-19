package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;

import java.time.LocalDate;

public record DonacionIndependienteResponse(
        Long id, // ID único de la donación independiente generada
        String descripcion,
        Long subcategoriaId,
        double cantidad,
        UnidadMedida unidad,
        EstadoDonacion estado, // Nace en "EN_DEPOSITO"
        LocalDate fechaVencimiento,
        Boolean esNuevo
) {
}
