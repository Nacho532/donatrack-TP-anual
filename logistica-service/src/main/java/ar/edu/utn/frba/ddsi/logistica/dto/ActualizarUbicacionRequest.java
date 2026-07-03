package ar.edu.utn.frba.ddsi.logistica.dto;

public record ActualizarUbicacionRequest(
        double latitud,
        double longitud,
        double velocidad
) {}
