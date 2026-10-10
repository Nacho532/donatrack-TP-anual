package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDateTime;

// Body de POST /entidades-beneficiarias/{id}/necesidades (DatosRecibidosNecesidad en donaciones-service)
public record CrearNecesidadRequest(
        Long subcategoriaId,
        String descripcion,
        double cantidad,
        String unidad,
        String tipo,
        LocalDateTime fechaVencimiento
) {}
