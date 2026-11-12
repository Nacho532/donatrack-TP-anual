package ar.edu.utn.frba.ddsi.authentication.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cambio de la propia contraseña: se pide la actual para que una sesión abierta ajena no alcance. */
public record CambioPasswordRequest(
        @NotBlank(message = "La contraseña actual es obligatoria.")
        String actual,
        @NotBlank(message = "La contraseña nueva es obligatoria.")
        @Size(min = 8, max = 64, message = "La contraseña nueva debe tener entre 8 y 64 caracteres.")
        String nueva
) {
}
