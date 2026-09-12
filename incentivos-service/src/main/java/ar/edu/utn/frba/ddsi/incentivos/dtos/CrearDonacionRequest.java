package ar.edu.utn.frba.ddsi.incentivos.dtos;

import java.time.LocalDate;
import java.util.UUID;

public record CrearDonacionRequest(
        UUID idDonacion,
        String nombre,
        UUID donanteId,
        int cantidadBienes,
        String categoria,
        LocalDate fecha,
        String contacto,
        String medio
){
}
