package ar.edu.utn.frba.ddsi.ssr.dto.response;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.Periodicidad;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.UnidadMedida;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Set;

/** Necesidad de una entidad (GET /entidades-beneficiarias/{id}/necesidades). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record NecesidadResumen(
        Long id,
        Long subcategoriaId,
        String subcategoriaNombre,
        String descripcion,
        double cantidadRequerida,
        double cantidadRecibida,
        UnidadMedida unidad,
        String tipo,    // RECURRENTE o EXTRAORDINARIA
        LocalDateTime fechaVencimiento,  // extraordinaria: fecha límite; recurrente: fin del período en curso
        String estado,
        String periodicidad              // SEMANAL o MENSUAL (solo recurrentes)
) {

    private static final Set<String> ACTIVAS = Set.of("ABIERTA", "PARCIALMENTE_SATISFECHA", "PENDIENTE");

    /** "3 de 10 unidades". */
    public String avanceTexto() {
        DecimalFormat f = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-AR")));
        return f.format(cantidadRecibida) + " de " + f.format(cantidadRequerida)
                + (unidad == null ? "" : " " + unidad.getEtiqueta().toLowerCase(Locale.ROOT));
    }

    /**
     * Lo que falta para cubrirla ("Faltan 24 unidades") o, si ya se cubrió, qué pasa ahora: una extraordinaria no pide
     * más; una recurrente espera al período siguiente.
     */
    public String restanteTexto() {
        double falta = Math.max(0, cantidadRequerida - cantidadRecibida);
        if (falta > 0) {
            DecimalFormat f = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-AR")));
            return "Faltan " + f.format(falta) + (unidad == null ? "" : " " + unidad.getEtiqueta().toLowerCase(Locale.ROOT))
                    + (extraordinaria() ? "" : " en este período");
        }
        return extraordinaria() ? "Cubierta: ya no pide más donaciones." : "Cubierta en este período.";
    }

    /** Porcentaje cubierto, de 0 a 100 (para la barra de progreso). */
    public int porcentaje() {
        if (cantidadRequerida <= 0) return 0;
        return (int) Math.min(100, Math.round(cantidadRecibida * 100 / cantidadRequerida));
    }

    /** Sigue abierta: no se cubrió ni se cerró. */
    public boolean activa() {
        return estado == null || ACTIVAS.contains(estado);
    }

    public boolean extraordinaria() {
        return "EXTRAORDINARIA".equals(tipo);
    }

    public String tipoTexto() {
        if (extraordinaria()) return "Extraordinaria";
        Periodicidad p = periodicidadElegida();
        return p == null ? "Recurrente" : "Recurrente " + p.getEtiqueta().toLowerCase(Locale.ROOT);
    }

    /** La periodicidad como enum, o null si no tiene (extraordinaria o recurrente cargada antes de existir el dato). */
    public Periodicidad periodicidadElegida() {
        if (periodicidad == null) return null;
        try {
            return Periodicidad.valueOf(periodicidad);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** Recurrente con periodicidad: su fecha es el fin del período, cuando vuelve a pedir la cantidad completa. */
    public boolean seRenueva() {
        return !extraordinaria() && periodicidadElegida() != null && fechaVencimiento != null;
    }

    public String estadoTexto() {
        if (estado == null) return "Abierta";
        return switch (estado) {
            case "PARCIALMENTE_SATISFECHA" -> "Cubierta en parte";
            case "SATISFECHA" -> "Cubierta";
            case "CERRADA" -> "Cerrada";
            case "PENDIENTE" -> "Pendiente";
            default -> "Abierta";
        };
    }
}
