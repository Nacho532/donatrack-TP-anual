package ar.edu.utn.frba.ddsi.ssr.dto.request;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.UnidadMedida;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

/**
 * Una fila de bien del formulario de donación. Se valida en el controller, solo si la fila tiene algún dato:
 * las filas vacías se ignoran.
 *
 * <p>Foto opcional: el navegador no puede volver a completar un campo de archivo, así que la foto se guarda apenas
 * llega ({@code archivo}) y desde ahí viaja como {@code fotoId} y {@code fotoNombre} en campos ocultos. Así no se
 * pierde al agregar una fila ni al mostrar un error.</p>
 */
@Getter
@Setter
@NoArgsConstructor
public class BienForm {

    private String descripcion;
    private Long subcategoriaId;
    private Double cantidad;
    private UnidadMedida unidad;

    // Solo alimentos (categorías perecederas). El input type="date" envía yyyy-MM-dd
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaVencimiento;

    // Solo mobiliario y vestimenta: true nuevo, false usado, null sin indicar
    private Boolean esNuevo;

    // Foto: archivo recién elegido (solo en el envío en que llega) y la ya guardada (campos ocultos)
    private MultipartFile archivo;
    private String fotoId;
    private String fotoNombre;
    private boolean quitarFoto;

    public boolean tieneFoto() {
        return fotoId != null && !fotoId.isBlank();
    }

    public boolean traeArchivo() {
        return archivo != null && !archivo.isEmpty();
    }

    public void sacarFoto() {
        fotoId = null;
        fotoNombre = null;
    }

    /** Una fila con solo una foto no está vacía: se piden los demás datos. */
    public boolean estaVacia() {
        return (descripcion == null || descripcion.isBlank()) && subcategoriaId == null && cantidad == null
                && unidad == null && fechaVencimiento == null && esNuevo == null && !tieneFoto() && !traeArchivo();
    }

    public BienRequest aRequest() {
        FotoRequest foto = tieneFoto() ? new FotoRequest(fotoId, fotoNombre) : null;
        return new BienRequest(descripcion.trim(), subcategoriaId, cantidad, unidad, fechaVencimiento, esNuevo, foto);
    }
}
