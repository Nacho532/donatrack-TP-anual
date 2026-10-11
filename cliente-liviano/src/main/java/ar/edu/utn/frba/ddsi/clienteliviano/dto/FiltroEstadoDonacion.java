package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.util.List;

public enum FiltroEstadoDonacion {
    TODAS("Todas", List.of()),
    EN_DEPOSITO("En depósito", List.of("REGISTRADA", "EN_DEPOSITO")),
    ASIGNADAS("Asignadas / en camino", List.of("ASIGNADA", "LISTA_PARA_ENTREGAR", "EN_TRASLADO")),
    ENTREGADAS("Entregadas", List.of("ENTREGADA")),
    NO_CONCRETADAS("No concretadas", List.of("ENTREGA_FALLIDA", "VENCIDA", "CANCELADA"));

    private final String etiqueta;
    private final List<String> estados;

    FiltroEstadoDonacion(String etiqueta, List<String> estados) {
        this.etiqueta = etiqueta;
        this.estados = estados;
    }

    public String getEtiqueta() { return etiqueta; }
    public List<String> getEstados() { return estados; }

    // Un valor desconocido o vacío cae en TODAS
    public static FiltroEstadoDonacion desde(String valor) {
        if (valor == null) return TODAS;
        try {
            return valueOf(valor.toUpperCase());
        } catch (IllegalArgumentException e) {
            return TODAS;
        }
    }
}