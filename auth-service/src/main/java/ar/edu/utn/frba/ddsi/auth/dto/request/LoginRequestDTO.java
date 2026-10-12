package ar.edu.utn.frba.ddsi.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank(message = "El mail no puede estar vacio")
        String mail,

        @NotBlank(message = "La contrasenia no puede estar vacia")
        String password
) {
}
