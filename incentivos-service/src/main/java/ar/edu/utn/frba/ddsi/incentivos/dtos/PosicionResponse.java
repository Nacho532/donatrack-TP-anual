package ar.edu.utn.frba.ddsi.incentivos.dtos;

public record PosicionResponse(
        int posicion,
        Long donanteId,
        String nombre,
        int misionesCumplidas
) {}
