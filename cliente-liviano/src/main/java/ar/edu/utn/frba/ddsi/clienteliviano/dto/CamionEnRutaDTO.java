package ar.edu.utn.frba.ddsi.clienteliviano.dto;


import java.time.LocalDateTime;

public record CamionEnRutaDTO(
        String rutaId,
        String entregaId,
        String patente,
        String carga,
        String destino,
        long paradasAntes,
        int avancePorcentaje,
        Double latitud,
        Double longitud,
        Double velocidad,
        LocalDateTime ultimaActualizacion
) {
    public boolean llegadaInminente() {
        return paradasAntes == 0;
    }

    public boolean tieneUbicacion() {
        return latitud != null && longitud != null;
    }
}