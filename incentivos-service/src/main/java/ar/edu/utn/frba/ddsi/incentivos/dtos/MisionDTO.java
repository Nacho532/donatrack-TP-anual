package ar.edu.utn.frba.ddsi.incentivos.dtos;

public record MisionDTO(
        String nombre,
        String descripcion,
        double progresoActual,
        double objetivo
) {}