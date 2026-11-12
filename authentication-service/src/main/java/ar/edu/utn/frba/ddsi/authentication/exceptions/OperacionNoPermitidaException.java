package ar.edu.utn.frba.ddsi.authentication.exceptions;

/** Regla de negocio de las cuentas internas que impide la operación (409), por ejemplo borrar la propia cuenta. */
public class OperacionNoPermitidaException extends RuntimeException {
    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
