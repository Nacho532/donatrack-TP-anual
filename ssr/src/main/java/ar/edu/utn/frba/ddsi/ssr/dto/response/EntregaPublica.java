package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Entrega realizada, tal como la devuelve logistica-service (GET /entregas?estado=ENTREGADA), con solo lo que se
 * puede mostrar en público: qué se entregó, a qué entidad, cuándo, en qué camión y las fotos de recepción.
 * No trae datos de la persona donante.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EntregaPublica(
        String id,
        Long entidadBeneficiariaId,
        String patenteCamion,
        LocalDateTime fechaEntrega,
        Donacion donacion,
        List<Foto> fotosRecepcion
) {

    /** Ids que asigna el almacenamiento de fotos del SSR (UUID + extensión). */
    private static final Pattern ID_FOTO =
            Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png)$");

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Donacion(String subcategoria, double cantidad) {
    }

    /** rutaArchivo guarda el id de la foto en el almacenamiento del SSR. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Foto(String rutaArchivo, String nombre) {
    }

    /** Solo las fotos que guardó el SSR: las de otros orígenes no se pueden mostrar con GET /fotos/{id}. */
    public List<Foto> fotosVisibles() {
        return fotosRecepcion == null ? List.of()
                : fotosRecepcion.stream().filter(f -> f.rutaArchivo() != null && ID_FOTO.matcher(f.rutaArchivo()).matches()).toList();
    }

    public String subcategoria() {
        return donacion == null || donacion.subcategoria() == null ? "Donación" : donacion.subcategoria();
    }

    public String cantidadTexto() {
        return donacion == null ? "" : new DecimalFormat("#,##0.##",
                DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-AR"))).format(donacion.cantidad());
    }
}
