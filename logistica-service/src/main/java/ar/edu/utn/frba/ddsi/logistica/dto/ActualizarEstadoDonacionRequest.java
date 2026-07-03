package ar.edu.utn.frba.ddsi.logistica.dto;

public record ActualizarEstadoDonacionRequest(
        String estado,
        String motivo,
        String usuarioResponsable,
        String camionPatente,
        String fechaHoraEvento,
        String linkSeguimiento
) {}
