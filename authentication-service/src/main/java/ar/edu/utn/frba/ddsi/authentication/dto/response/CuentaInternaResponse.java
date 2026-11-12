package ar.edu.utn.frba.ddsi.authentication.dto.response;

import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;

import java.util.UUID;

/** Cuenta interna para el listado de P35 (nunca incluye la contraseña). */
public record CuentaInternaResponse(UUID id, String nombre, String email, Rol rol) {

    public static CuentaInternaResponse desde(Usuario usuario) {
        return new CuentaInternaResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol());
    }
}
