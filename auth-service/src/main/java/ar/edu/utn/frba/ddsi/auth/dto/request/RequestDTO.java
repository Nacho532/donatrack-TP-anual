package ar.edu.utn.frba.ddsi.auth.dto.request;

import ar.edu.utn.frba.ddsi.auth.enums.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestDTO(
        @Email(message = "el mail no tiene formato valido")
        @NotBlank(message = "El mail no puede estar vacio")
        String mail,

        @NotBlank(message = "La contrasenia no puede estar vacia")
        @Size(min = 8,max =20, message = "La contrasenia debe ser entre 8 y 20 caracteres")
        String password
) {
}
