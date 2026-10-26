package ar.edu.utn.frba.ddsi.ssr.dto.response;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.UnidadMedida;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Donación independiente que generó la segmentación (DonacionResumidaDTO de donaciones-service). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionCreada(
        Long id,
        double cantidadTotal,
        UnidadMedida unidad,
        String subcategoriaNombre,
        LocalDate fechaVencimiento,
        Boolean esNuevo,
        String estado,
        List<FotoReferencia> fotos
) implements Serializable {

    public List<FotoReferencia> fotosOVacio() {
        return fotos == null ? List.of() : fotos;
    }

    /** "12 unidades", "2,5 kilogramos": sin decimales de más y con coma decimal. */
    public String cantidadTexto() {
        DecimalFormat formato = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-AR")));
        return formato.format(cantidadTotal) + (unidad == null ? "" : " " + unidad.getEtiqueta().toLowerCase(Locale.ROOT));
    }
}
