package ar.edu.utn.frba.ddsi.ssr.dto.response;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.UnidadMedida;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

/**
 * Donación independiente tal como la devuelve GET /donaciones de donaciones-service (DonacionResumidaDTO).
 * Solo se leen los campos que usa la pantalla de donaciones en depósito.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionEnDeposito(
        Long id,
        double cantidadTotal,
        UnidadMedida unidad,
        String subcategoriaNombre,
        LocalDate fechaVencimiento,
        Boolean esNuevo,
        EstadoDonacion estado,
        List<Bien> bienesAsociados,
        List<CambioDeEstado> historial
) {

    /** Días de anticipación con los que se avisa que una donación está por vencer. */
    public static final int DIAS_POR_VENCER = 7;
    private static final ZoneId ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Bien(String descripcion, double cantidad, UnidadMedida unidad) {
        public String cantidadTexto() {
            return DonacionEnDeposito.cantidadTexto(cantidad, unidad);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CambioDeEstado(LocalDateTime fecha, EstadoDonacion estadoAnterior, EstadoDonacion estadoNuevo,
                                 String motivo, String usuarioResponsable) {}

    public DonacionEnDeposito {
        bienesAsociados = bienesAsociados == null ? List.of() : List.copyOf(bienesAsociados);
        historial = historial == null ? List.of() : List.copyOf(historial);
    }

    public boolean enDeposito() {
        return estado == EstadoDonacion.EN_DEPOSITO;
    }

    /** La fecha de vencimiento ya pasó (el mismo día del vencimiento todavía no está vencida). */
    public boolean vencida() {
        return fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now(ARGENTINA));
    }

    /** Vence hoy o en los próximos {@value #DIAS_POR_VENCER} días. */
    public boolean porVencer() {
        return fechaVencimiento != null && !vencida() && diasParaVencer() <= DIAS_POR_VENCER;
    }

    public long diasParaVencer() {
        return fechaVencimiento == null ? Long.MAX_VALUE : ChronoUnit.DAYS.between(LocalDate.now(ARGENTINA), fechaVencimiento);
    }

    public String cantidadTexto() {
        return cantidadTexto(cantidadTotal, unidad);
    }

    /** "Nuevo", "Usado" o vacío si la categoría no lo pide. */
    public String condicionTexto() {
        return esNuevo == null ? "" : (esNuevo ? "Nuevo" : "Usado");
    }

    /** "12 unidades", "2,5 kilogramos". */
    static String cantidadTexto(double cantidad, UnidadMedida unidad) {
        String numero = BigDecimal.valueOf(cantidad).stripTrailingZeros().toPlainString().replace('.', ',');
        return unidad == null ? numero : numero + " " + unidad.getEtiqueta().toLowerCase(Locale.ROOT);
    }
}
