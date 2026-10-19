package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.time.LocalDateTime;

public record HistorialDonacionResumidoDTO(
        LocalDateTime fecha,
        EstadoDonacion estadoAnterior,
        EstadoDonacion estadoNuevo,
        String motivo,
        String usuarioResponsable
) {}
