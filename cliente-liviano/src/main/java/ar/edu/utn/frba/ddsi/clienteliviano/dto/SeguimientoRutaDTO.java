package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDateTime;

public record SeguimientoRutaDTO(
        String rutaId,
        String estadoRuta,
        String camionPatente,
        UbicacionDTO ubicacionActual,
        double avance
) {
    public record UbicacionDTO(Double latitud, Double longitud, Double velocidad, LocalDateTime fechaHora) {}

    public boolean enCurso() {
        return "INICIADA".equals(estadoRuta);
    }
}
