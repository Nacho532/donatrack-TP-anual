package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.math.BigDecimal;

public record SugerenciaDTO(
        Long necesidadId,
        Long entidadId,
        String razonSocial,
        String descripcionNecesidad,
        BigDecimal cantidadRequerida,
        String tipoUrgencia
) {
    public String tipoLegible() {
        if (tipoUrgencia == null) return "Necesidad";
        return switch (tipoUrgencia) {
            case "EXTRAORDINARIA" -> "Necesidad Extraordinaria";
            case "RECURRENTE" -> "Necesidad Recurrente";
            default -> tipoUrgencia;
        };
    }

    public String tagCss() {
        return "EXTRAORDINARIA".equals(tipoUrgencia)
                ? "suggestion-card__tag--extraordinaria"
                : "suggestion-card__tag--recurrente";
    }

    // 30 en vez de 30.0000
    public String cantidadLegible() {
        return cantidadRequerida == null ? "-" : cantidadRequerida.stripTrailingZeros().toPlainString();
    }
}