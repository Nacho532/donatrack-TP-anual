package ar.edu.utn.frba.ddsi.auth.dto.request;

import ar.edu.utn.frba.ddsi.auth.enums.Rol;

public record RequestDTO(
        String mail,
        String password,
        Rol rol
) {
}
