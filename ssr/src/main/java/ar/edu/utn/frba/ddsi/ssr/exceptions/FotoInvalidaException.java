package ar.edu.utn.frba.ddsi.ssr.exceptions;

/**
 * La foto subida no se acepta: no es JPG ni PNG, pesa demasiado, es demasiado grande o no se puede leer.
 * El mensaje dice qué hacer y se muestra en el campo de la foto.
 */
public class FotoInvalidaException extends RuntimeException {

    public FotoInvalidaException(String mensaje) {
        super(mensaje);
    }

    public FotoInvalidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
