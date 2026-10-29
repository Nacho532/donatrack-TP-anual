package ar.edu.utn.frba.ddsi.ssr.dto.response;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.UnidadMedida;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Necesidad de una entidad (GET /entidades-beneficiarias/{id}/necesidades), solo para consultarla. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record NecesidadResumen(
        Long id,
        String subcategoriaNombre,
        String descripcion,
        double cantidadRequerida,
        double cantidadRecibida,
        UnidadMedida unidad,
        String tipo,    // PUNTUAL o RECURRENTE
        String estado
) {

    /** "3 de 10 unidades". */
    public String avanceTexto() {
        DecimalFormat f = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-AR")));
        return f.format(cantidadRecibida) + " de " + f.format(cantidadRequerida)
                + (unidad == null ? "" : " " + unidad.getEtiqueta().toLowerCase(Locale.ROOT));
    }
}
