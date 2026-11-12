package ar.edu.utn.frba.ddsi.authentication.dto.request;

import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Alta de una cuenta interna (persona administradora o chofer) por una persona administradora. */
public record CuentaInternaRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre puede tener hasta 100 caracteres.")
        String nombre,
        @NotBlank(message = "El email es obligatorio.")
        @Email(message = "El email no tiene un formato válido.")
        String email,
        @NotNull(message = "El rol es obligatorio.")
        Rol rol
) {
}
