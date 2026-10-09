package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDate;
import java.util.List;

public record DonacionResumidaDTO(
        Long id,
        double cantidadTotal,
        String unidad,
        String subcategoriaNombre,
        LocalDate fechaVencimiento,
        Boolean esNuevo,
        String estado,
        List<BienResumidoDTO> bienesAsociados,
        List<HistorialDonacionResumidoDTO> historial
) {}
