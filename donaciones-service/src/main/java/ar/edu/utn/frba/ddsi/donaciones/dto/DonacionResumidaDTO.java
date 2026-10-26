package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;

import java.time.LocalDate;
import java.util.List;

public record DonacionResumidaDTO(
        Long id,
        double cantidadTotal,
        UnidadMedida unidad,
        String subcategoriaNombre,
        LocalDate fechaVencimiento,
        Boolean esNuevo,
        EstadoDonacion estado,
        List<BienResumidoDTO> bienesAsociados, // Trazabilidad de los bienes físicos agrupados
        List<HistorialDonacionResumidoDTO> historial,
        List<FotoDTO> fotos
) {}
