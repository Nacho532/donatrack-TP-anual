package ar.edu.utn.frba.ddsi.donaciones.dto;

public record ImportacionDonantesResponse(
        long donantesCreados,
        long donantesActualizados,
        long filasOmitidas,
        long tiempoProcesamientoMs
) {
}