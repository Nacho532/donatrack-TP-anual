package ar.edu.utn.frba.ddsi.clienteliviano.dto;

public record MisionDTO(
        String nombre,
        String descripcion,
        double progresoActual,
        double objetivo
) {}