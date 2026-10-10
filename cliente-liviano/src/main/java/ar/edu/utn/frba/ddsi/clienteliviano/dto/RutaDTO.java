package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDate;
import java.util.List;

public record RutaDTO(
        String id,
        CamionDTO camion,
        LocalDate fecha,
        String estado,
        List<EntregaDTO> entregas
) {}
