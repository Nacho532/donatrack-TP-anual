package ar.edu.utn.frba.ddsi.ssr.dto.request;

import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Edición de una entidad beneficiaria por la persona administradora: datos, representantes y ubicación.
 * Los representantes se validan en el controller (como los bienes de una donación): las filas vacías se ignoran.
 */
@Getter
@Setter
@NoArgsConstructor
public class EntidadForm {

    public static final int MAX_REPRESENTANTES = 10;

    @NotBlank(message = "Ingresá la razón social.")
    @Size(max = 255, message = "Usá hasta 255 caracteres.")
    private String razonSocial;

    @NotBlank(message = "Ingresá la dirección.")
    @Size(max = 255, message = "Usá hasta 255 caracteres.")
    private String direccion;

    @NotBlank(message = "Ingresá un teléfono.")
    @Pattern(regexp = "^[0-9+()\\s-]{8,20}$", message = "Ingresá solo números, por ejemplo: 11 4567-8901.")
    private String telefono;

    private List<RepresentanteForm> representantes = new ArrayList<>();

    // Ubicación: las dos coordenadas o ninguna
    @DecimalMin(value = "-90", message = "La latitud va de -90 a 90.")
    @DecimalMax(value = "90", message = "La latitud va de -90 a 90.")
    private Double latitud;

    @DecimalMin(value = "-180", message = "La longitud va de -180 a 180.")
    @DecimalMax(value = "180", message = "La longitud va de -180 a 180.")
    private Double longitud;

    @AssertTrue(message = "Completá las dos coordenadas, o dejá las dos vacías.")
    public boolean isUbicacionCompleta() {
        return (latitud == null) == (longitud == null);
    }

    public static EntidadForm desde(EntidadRespuesta entidad) {
        EntidadForm form = new EntidadForm();
        form.setRazonSocial(entidad.razonSocial());
        form.setDireccion(entidad.direccion());
        form.setTelefono(entidad.telefono());
        entidad.representantesOVacio().forEach(r ->
                form.getRepresentantes().add(new RepresentanteForm(r.nombre(), r.correoElectronico())));
        form.agregarFila(); // una fila vacía para sumar otro representante
        form.setLatitud(entidad.latitud());
        form.setLongitud(entidad.longitud());
        return form;
    }

    public boolean puedeAgregarFila() {
        return representantes.size() < MAX_REPRESENTANTES;
    }

    public void agregarFila() {
        if (puedeAgregarFila()) {
            representantes.add(new RepresentanteForm());
        }
    }

    public void quitarFilasVacias() {
        representantes.removeIf(r -> r == null || r.estaVacio());
    }

    public EntidadActualizacionRequest aRequest() {
        return new EntidadActualizacionRequest(razonSocial.trim(), direccion.trim(), telefono.trim(),
                representantes.stream().map(RepresentanteForm::aRequest).toList(), latitud, longitud);
    }
}
