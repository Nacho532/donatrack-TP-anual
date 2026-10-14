package ar.edu.utn.frba.ddsi.authentication.dto.response;

import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;

import java.util.UUID;

public record UsuarioResponse(UUID id, String email, Rol rol) {

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getEmail(), usuario.getRol());
    }
}
