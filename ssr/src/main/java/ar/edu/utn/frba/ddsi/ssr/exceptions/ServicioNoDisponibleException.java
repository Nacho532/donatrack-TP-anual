package ar.edu.utn.frba.ddsi.ssr.exceptions;

/** No se pudo comunicar con un servicio (caído, sin red o respuesta inesperada). */
public class ServicioNoDisponibleException extends RuntimeException {

    public ServicioNoDisponibleException(String servicio, Throwable causa) {
        super("No se pudo comunicar con el servicio de " + servicio + ".", causa);
    }
}
