package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDateTime;

public record UbicacionCamion(
        double latitud,
        double longitud,
        double velocidad,
        LocalDateTime fechaHora
) {}