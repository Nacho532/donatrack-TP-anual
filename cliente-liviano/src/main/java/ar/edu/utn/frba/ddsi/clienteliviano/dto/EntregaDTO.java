package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDateTime;
import java.util.List;

public record EntregaDTO(
        String id,
        DonacionAEntregarDTO donacion,
        Long entidadBeneficiariaId,
        String direccionDestino,
        int orden,
        String patenteCamion,
        String estado,
        LocalDateTime fechaEntrega,
        List<FotoDTO> fotosRecepcion,
        String justificacionFallo
) {
    public String descripcionCarga() {
        return donacion != null ? donacion.descripcionCarga() : "-";
    }

    public boolean estaEnTraslado() {
        return "EN_TRASLADO".equals(estado);
    }

    public boolean tieneFotos() {
        return fotosRecepcion != null && !fotosRecepcion.isEmpty();
    }

    public String estadoLegible() {
        if (estado == null) return "-";
        return switch (estado) {
            case "PENDIENTE" -> "Planificada";
            case "EN_TRASLADO" -> "En Traslado";
            case "ENTREGADA" -> "Entregada";
            case "NO_RECIBIDA" -> "No Recibida";
            default -> estado;
        };
    }

    // Modificador de .status-badge en styles.css
    public String estadoCss() {
        if (estado == null) return "status-badge--neutral";
        return switch (estado) {
            case "EN_TRASLADO" -> "status-badge--warning";
            case "ENTREGADA" -> "status-badge--success";
            case "NO_RECIBIDA" -> "status-badge--danger";
            default -> "status-badge--neutral";
        };
    }
}
