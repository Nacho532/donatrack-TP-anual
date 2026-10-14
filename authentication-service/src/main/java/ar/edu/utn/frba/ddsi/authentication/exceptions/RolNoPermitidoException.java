package ar.edu.utn.frba.ddsi.authentication.exceptions;

import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;

public class RolNoPermitidoException extends RuntimeException {

    public RolNoPermitidoException(Rol rol) {
        super("El rol " + rol + " no puede registrarse desde el registro público.");
    }
}
