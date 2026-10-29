package ar.edu.utn.frba.ddsi.ssr.dto.response;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoCamion;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Camión tal como lo devuelve logistica-service (GET /camiones).
 *
 * @param id               id de Mongo (texto)
 * @param capacidadVolumen m³
 * @param altura           m
 * @param capacidadCarga   kg
 * @param ubicacionActual  último reporte del GPS (solo mientras estuvo en ruta), o null
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CamionRespuesta(
        String id,
        String patente,
        double capacidadVolumen,
        double altura,
        double capacidadCarga,
        EstadoCamion estado,
        Ubicacion ubicacionActual
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Ubicacion(double latitud, double longitud, double velocidad, LocalDateTime fechaHora) {
    }

    public boolean enRuta() {
        return estado == EstadoCamion.EN_RUTA;
    }

    public String volumenTexto() {
        return numero(capacidadVolumen) + " m³";
    }

    public String alturaTexto() {
        return numero(altura) + " m";
    }

    public String cargaTexto() {
        return numero(capacidadCarga) + " kg";
    }

    /** "1.500", "2,5": sin decimales de más, con coma decimal. */
    private static String numero(double valor) {
        return new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-AR"))).format(valor);
    }
}
