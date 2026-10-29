package ar.edu.utn.frba.ddsi.logistica.exception;

/**
 * El camión pedido no existe (o el id no tiene el formato de Mongo). El controller responde 404.
 * Extiende IllegalArgumentException para que el código que ya la atrapaba como tal siga funcionando.
 */
public class CamionNoEncontradoException extends IllegalArgumentException {

    public CamionNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
