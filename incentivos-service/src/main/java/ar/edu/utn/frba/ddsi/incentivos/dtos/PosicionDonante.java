package ar.edu.utn.frba.ddsi.incentivos.dtos;

/** Posición del donante en el último ranking mensual generado (null en la respuesta si no figura). */
public record PosicionDonante(
        int anio,
        int mes,
        int posicion,
        int misionesCumplidas,
        int participantes
) {}
