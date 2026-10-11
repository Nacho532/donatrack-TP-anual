package ar.edu.utn.frba.ddsi.clienteliviano.dto;

public record ImportacionDonantesDTO(
        long donantesCreados,
        long donantesActualizados,
        long filasOmitidas,
        long tiempoProcesamientoMs
) {
    public long totalProcesados() {
        return donantesCreados + donantesActualizados;
    }

    // "1,8 s" o "350 ms"
    public String tiempoLegible() {
        return tiempoProcesamientoMs >= 1000
                ? String.format("%.1f s", tiempoProcesamientoMs / 1000.0)
                : tiempoProcesamientoMs + " ms";
    }
}
