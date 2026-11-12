package ar.edu.utn.frba.ddsi.ssr.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Cambio de la propia contraseña. Las mismas reglas de largo que el registro (8 a 64). */
@Getter
@Setter
@NoArgsConstructor
public class CambioPasswordForm {

    @NotBlank(message = "Ingresá tu contraseña actual.")
    private String actual;

    @NotBlank(message = "Ingresá la contraseña nueva.")
    @Size(min = 8, max = 64, message = "La contraseña nueva debe tener entre 8 y 64 caracteres.")
    private String nueva;

    @NotBlank(message = "Repetí la contraseña nueva.")
    private String confirmacion;

    /** Validación que cruza dos campos: el error queda en la propiedad "coinciden" y se muestra junto a la confirmación. */
    @AssertTrue(message = "Las dos contraseñas nuevas no coinciden.")
    public boolean isCoinciden() {
        return nueva == null || confirmacion == null || nueva.equals(confirmacion);
    }
}
