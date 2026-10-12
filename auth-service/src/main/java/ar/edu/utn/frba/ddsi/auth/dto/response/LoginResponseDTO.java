package ar.edu.utn.frba.ddsi.auth.dto.response;

import ar.edu.utn.frba.ddsi.auth.enums.Rol;

public record LoginResponseDTO(
        String token,
        String mail,
        Rol rol,
        Long usuarioId
) {
}
