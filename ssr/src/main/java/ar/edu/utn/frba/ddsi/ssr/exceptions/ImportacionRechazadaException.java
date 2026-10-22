package ar.edu.utn.frba.ddsi.ssr.exceptions;

/** Donaciones rechazó el archivo de la importación (400), por ejemplo porque no se pudo leer. */
public class ImportacionRechazadaException extends RuntimeException {

    public ImportacionRechazadaException(String mensaje) {
        super(mensaje);
    }
}
