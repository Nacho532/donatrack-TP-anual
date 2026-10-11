package ar.edu.utn.frba.ddsi.clienteliviano.dto;

public record CamionDTO(
        String id,
        String patente,
        double capacidadCarga,
        double capacidadVolumen,
        double altura,
        String estado,
        String resumen
) {}
