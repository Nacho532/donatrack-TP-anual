package ar.edu.utn.frba.ddsi.auth.dto.response;

import ar.edu.utn.frba.ddsi.auth.enums.Rol;

import java.util.UUID;

public record ResponseDTO(
        UUID id,
        String mail,
        Rol rol
) {
}
