package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public record InventarioItemDTO(
        Long id,
        String bien,
        String subcategoria,
        String estado,
        LocalDate fechaVencimiento
) {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public boolean vencida() {
        return fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now());
    }

    public boolean puedeDarseDeBaja() {
        return "EN_DEPOSITO".equals(estado);
    }

    public String estadoLegible() {
        String base = switch (estado) {
            case "EN_DEPOSITO" -> "En Depósito";
            case "ASIGNADA" -> "Asignada";
            case "LISTA_PARA_ENTREGAR" -> "Lista para Entregar";
            default -> estado;
        };
        if (vencida()) {
            return base + " · venció el " + fechaVencimiento.format(FORMATO);
        }
        if (fechaVencimiento != null) {
            return base + " · vence el " + fechaVencimiento.format(FORMATO);
        }
        return base;
    }

    public String estadoCss() {
        if (vencida()) return "status-badge--warning";
        return "EN_DEPOSITO".equals(estado) ? "status-badge--info" : "status-badge--neutral";
    }
    public static InventarioItemDTO desde(DonacionResumidaDTO d) {
        String cantidad = numero(d.cantidadTotal()) + " " + unidadLegible(String.valueOf(d.unidad()));
        String estadoBien = d.esNuevo() == null ? "" : (d.esNuevo() ? " (nuevo)" : " (usado)");
        return new InventarioItemDTO(
                d.id(),
                cantidad + " · " + d.subcategoriaNombre() + estadoBien,
                d.subcategoriaNombre(),
                String.valueOf(d.estado()),
                d.fechaVencimiento());
    }

    private static String unidadLegible(String unidad) {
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
