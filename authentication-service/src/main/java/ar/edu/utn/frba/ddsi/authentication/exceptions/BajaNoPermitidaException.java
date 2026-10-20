package ar.edu.utn.frba.ddsi.authentication.exceptions;

import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;

/**
 * La baja por compensación solo deshace registros públicos (DONANTE, ENTIDAD).
 * Las cuentas de ADMIN y CHOFER no se crean desde el registro, así que tampoco se borran por esta vía (403).
 */
public class BajaNoPermitidaException extends RuntimeException {

    public BajaNoPermitidaException(Rol rol) {
        super("Una cuenta con rol " + rol + " no se puede dar de baja como compensación del registro.");
    }
}
