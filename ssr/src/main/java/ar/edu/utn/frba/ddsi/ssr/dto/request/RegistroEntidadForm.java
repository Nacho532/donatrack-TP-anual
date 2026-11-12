package ar.edu.utn.frba.ddsi.ssr.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

/**
 * Registro de una entidad beneficiaria. Quien crea la cuenta queda como su representante
 * designado: a su email llegan los avisos de la entidad.
 */
@Getter
@Setter
@NoArgsConstructor
public class RegistroEntidadForm extends RegistroCuentaForm {

    @NotBlank(message = "Ingresá la razón social.")
    @Size(max = 255, message = "Usá hasta 255 caracteres.")
    private String razonSocial;

    @NotBlank(message = "Ingresá la dirección.")
    @Size(max = 255, message = "Usá hasta 255 caracteres.")
    private String direccion;

    @NotBlank(message = "Ingresá un teléfono.")
    @Pattern(regexp = "^[0-9+()\\s-]{8,20}$", message = "Ingresá solo números, por ejemplo: 11 4567-8901.")
    private String telefono;

    // Ubicación opcional (F08): las dos coordenadas o ninguna. Si falta, la carga la administración (P34).
    @jakarta.validation.constraints.DecimalMin(value = "-90", message = "La latitud va de -90 a 90.")
    @jakarta.validation.constraints.DecimalMax(value = "90", message = "La latitud va de -90 a 90.")
    private Double latitud;

    @jakarta.validation.constraints.DecimalMin(value = "-180", message = "La longitud va de -180 a 180.")
    @jakarta.validation.constraints.DecimalMax(value = "180", message = "La longitud va de -180 a 180.")
    private Double longitud;

    @jakarta.validation.constraints.AssertTrue(message = "Completá las dos coordenadas, o dejá las dos vacías.")
    public boolean isUbicacionCompleta() {
        return (latitud == null) == (longitud == null);
    }

    @NotBlank(message = "Ingresá tu nombre y apellido.")
    @Size(max = 255, message = "Usá hasta 255 caracteres.")
    private String nombreRepresentante;

    public EntidadRequest aEntidadRequest(UUID usuarioId) {
        return new EntidadRequest(
                razonSocial.trim(),
                direccion.trim(),
                telefono.trim(),
                List.of(new RepresentanteRequest(nombreRepresentante.trim(), emailNormalizado())),
                usuarioId,
                latitud,
                longitud
        );
    }
}
