package ar.edu.utn.frba.ddsi.incentivos.dtos;

/**
 * Totales de un donante en un período.
 *
 * @param entregasExitosas       donaciones que recibió una entidad beneficiaria
 * @param organizacionesAyudadas entidades beneficiarias distintas que recibieron sus donaciones
 */
public record TotalesActividad(
        long donaciones,
        long bienes,
        long entregasExitosas,
        long organizacionesAyudadas,
        long misionesCumplidas
) {}
