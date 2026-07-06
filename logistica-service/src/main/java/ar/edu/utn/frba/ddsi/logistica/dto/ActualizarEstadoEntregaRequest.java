package ar.edu.utn.frba.ddsi.logistica.dto;

import java.util.List;

public record ActualizarEstadoEntregaRequest(
        String estado,
        List<FotoDto> fotos,
        String motivo,
        String usuarioResponsable
) {}
