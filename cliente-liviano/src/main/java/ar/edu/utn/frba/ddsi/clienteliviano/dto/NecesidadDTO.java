package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record NecesidadDTO(
        Long id,
        Long entidadBeneficiariaId,
        String entidadBeneficiariaRazonSocial,
        Long subcategoriaId,
        String subcategoriaNombre,
        String descripcion,
        double cantidadRequerida,
        double cantidadRecibida,
        String unidad,
        String tipo,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaVencimiento,
        String estado
) {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public boolean cubierta() {
        return cantidadRequerida > 0 && cantidadRecibida >= cantidadRequerida;
    }

    // De 0 a 100, para el ancho de la barra
    public int porcentaje() {
        if (cantidadRequerida <= 0) return 0;
        return (int) Math.min(100, Math.round(cantidadRecibida * 100 / cantidadRequerida));
    }

    public String progreso() {
        return numero(cantidadRecibida) + " de " + numero(cantidadRequerida) + " " + unidadLegible();
    }

    public String faltante() {
        return numero(Math.max(0, cantidadRequerida - cantidadRecibida)) + " " + unidadLegible();
    }

    public String tipoLegible() {
        return "EXTRAORDINARIA".equals(tipo) ? "Necesidad Extraordinaria" : "Necesidad Recurrente";
    }

    public String tagCss() {
        return "EXTRAORDINARIA".equals(tipo)
                ? "suggestion-card__tag--extraordinaria"
                : "suggestion-card__tag--recurrente";
    }

    public String vencimientoLegible() {
        return fechaVencimiento == null ? null : "Vence el " + fechaVencimiento.format(FORMATO);
    }

    private String unidadLegible() {
        if (unidad == null) return "";
        return switch (unidad) {
            case "KILOGRAMOS" -> "kg";
            case "LITROS" -> "litros";
            case "METROS" -> "metros";
            default -> "unidades";
        };
    }

    private static String numero(double valor) {
        return valor == Math.floor(valor) ? String.valueOf((long) valor) : String.valueOf(valor);
    }
}
