package ar.edu.utn.frba.ddsi.donaciones.dto;

import java.time.LocalDate;

public record IncentivosDonacionRequest(
        Long idDonacion,
        String nombre,
        Long donanteId,
        int cantidadBienes,
        String categoria,
        LocalDate fecha
) {}
