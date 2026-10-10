package ar.edu.utn.frba.ddsi.clienteliviano.dto;

// Camión de una ruta iniciada que lleva una entrega para la entidad actual
public record CamionEnRutaDTO(
        String patente,
        String carga,
        long paradasAntes,
        int avancePorcentaje
) {
    public boolean llegadaInminente() {
        return paradasAntes == 0;
    }
}
