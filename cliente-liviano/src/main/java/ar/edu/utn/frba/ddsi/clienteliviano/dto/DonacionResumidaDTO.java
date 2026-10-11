package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDate;
import java.util.List;

public record DonacionResumidaDTO(
        Long id,
        double cantidadTotal,
        String unidad,
        String subcategoriaNombre,
        LocalDate fechaVencimiento,
        Boolean esNuevo,
        String estado,
        List<BienResumidoDTO> bienesAsociados,
        List<HistorialDonacionResumidoDTO> historial
) {
    public String estadoLegible() {
        if (estado == null) return "-";
        return switch (estado) {
            case "REGISTRADA" -> "Registrada";
            case "EN_DEPOSITO" -> "En depósito";
            case "ASIGNADA" -> "Asignada";
            case "LISTA_PARA_ENTREGAR" -> "Lista para entregar";
            case "EN_TRASLADO" -> "En camino";
            case "ENTREGADA" -> "Entregada";
            case "ENTREGA_FALLIDA" -> "Entrega fallida";
            case "VENCIDA" -> "Vencida";
            case "CANCELADA" -> "Cancelada";
            default -> estado;
        };
    }

    public String estadoCss() {
        if (estado == null) return "status-badge--neutral";
        return switch (estado) {
            case "ENTREGADA" -> "status-badge--success";
            case "ASIGNADA", "LISTA_PARA_ENTREGAR", "EN_TRASLADO" -> "status-badge--info";
            case "ENTREGA_FALLIDA", "VENCIDA", "CANCELADA" -> "status-badge--danger";
            default -> "status-badge--neutral";
        };
    }
}
