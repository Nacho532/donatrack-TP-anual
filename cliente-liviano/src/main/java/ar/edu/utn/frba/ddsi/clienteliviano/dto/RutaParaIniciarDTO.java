package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.util.List;

public record RutaParaIniciarDTO(
        String id,
        String patente,
        String fecha,
        String estado,
        List<ParadaDTO> paradas
) {}
