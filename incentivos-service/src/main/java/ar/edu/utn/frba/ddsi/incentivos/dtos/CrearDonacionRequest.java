package ar.edu.utn.frba.ddsi.incentivos.dtos;

import java.time.LocalDate;

public record CrearDonacionRequest(
        Long idDonacion,
        String nombre,
        Long donanteId,
        int cantidadBienes,
        String categoria,
        LocalDate fecha,
        String contacto,
        String medio
){
}
