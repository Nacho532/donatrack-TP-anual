package ar.edu.utn.frba.ddsi.authentication.exceptions;

/** Se llamó a un endpoint interno sin la clave interna o con una clave incorrecta (403). */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException() {
        super("Este endpoint es de uso interno entre servicios.");
    }
}
