package ar.edu.utn.frba.ddsi.ssr.exceptions;

/**
 * Un servicio rechazó una operación del panel (400, 404 o 409), por ejemplo un nombre repetido o una
 * categoría que todavía tiene subcategorías. El mensaje es el del servicio y se muestra tal cual.
 */
public class OperacionRechazadaException extends RuntimeException {

    public OperacionRechazadaException(String mensaje) {
        super(mensaje);
    }
}
