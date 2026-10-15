package ar.edu.utn.frba.ddsi.authentication.dto.response;

import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;

import java.util.UUID;

public record LoginResponse(String token, UUID id, Rol rol) {
}
