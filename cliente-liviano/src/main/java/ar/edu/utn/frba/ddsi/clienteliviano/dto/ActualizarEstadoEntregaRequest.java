package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.util.List;

// Body de PATCH /logistica-service/entregas/{id}
public record ActualizarEstadoEntregaRequest(
        String estado,
        List<FotoDTO> fotos,
        String motivo,
        String usuarioResponsable
) {}
