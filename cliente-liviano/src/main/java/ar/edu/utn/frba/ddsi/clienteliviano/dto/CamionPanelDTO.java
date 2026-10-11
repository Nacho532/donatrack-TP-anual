package ar.edu.utn.frba.ddsi.clienteliviano.dto;

public record CamionPanelDTO(
        String id,
        String patente,
        String estado,
        String capacidades,
        String rutaPlanificadaId,
        String fechaRutaPlanificada,
        String rutaEnCursoId
) {
    public String estadoLegible() {
        if (rutaEnCursoId != null) return "En Ruta";
        if (rutaPlanificadaId != null) return "Ruta Planificada";
        return switch (estado) {
            case "DISPONIBLE" -> "Disponible en Depósito";
            case "FUERA_DE_SERVICIO" -> "Fuera de Servicio";
            case "EN_RUTA" -> "En Ruta";
            default -> estado;
        };
    }

    public String estadoCss() {
        if (rutaEnCursoId != null || "EN_RUTA".equals(estado)) return "status-badge--warning";
        if (rutaPlanificadaId != null) return "status-badge--info";
        if ("FUERA_DE_SERVICIO".equals(estado)) return "status-badge--danger";
        return "status-badge--success";
    }

    public String cardCss() {
        if (rutaEnCursoId != null || "EN_RUTA".equals(estado)) return "truck-card--enroute";
        if (rutaPlanificadaId != null) return "truck-card--planned";
        if ("FUERA_DE_SERVICIO".equals(estado)) return "truck-card--maintenance";
        return "";
    }

    public String detalle() {
        if (rutaEnCursoId != null) return "Recorrido en curso.";
        if (rutaPlanificadaId != null) return "Ruta planificada para el " + fechaRutaPlanificada + ". Falta asignar chofer e iniciar el recorrido.";
        if ("FUERA_DE_SERVICIO".equals(estado)) return "Retirado de la flota hasta que se lo reactive.";
        return "Sin ruta asignada. Se va a incluir en la próxima planificación si hay donaciones pendientes.";
    }
}
