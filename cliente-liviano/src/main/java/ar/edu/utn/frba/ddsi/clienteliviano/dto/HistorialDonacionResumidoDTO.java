package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDateTime;

public record HistorialDonacionResumidoDTO(
        LocalDateTime fecha,
        String estadoAnterior,
        String estadoNuevo,
        String motivo,
        String usuarioResponsable
) {}
