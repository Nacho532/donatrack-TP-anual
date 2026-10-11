package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.util.List;

public record RutaDetalleDTO(
        String id,
        String fecha,
        String estado,
        CamionDTO camion,
        List<EntregaDTO> entregas
) {}
