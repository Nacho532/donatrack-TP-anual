package ar.edu.utn.frba.ddsi.ssr.exceptions;

/** Un servicio rechazó los datos del registro (400), por ejemplo un documento ya cargado. */
public class RegistroRechazadoException extends RuntimeException {

    public RegistroRechazadoException(String mensaje) {
        super(mensaje);
    }
}
