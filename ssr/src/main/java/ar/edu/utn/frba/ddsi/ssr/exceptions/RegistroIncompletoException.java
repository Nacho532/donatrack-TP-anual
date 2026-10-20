package ar.edu.utn.frba.ddsi.ssr.exceptions;

/**
 * La cuenta se creó pero no se sabe si el perfil quedó guardado (donaciones no respondió a tiempo,
 * devolvió 5xx o no hubo red). No se compensa: el próximo intento con el mismo email y contraseña
 * retoma el registro y el alta del perfil es idempotente (se busca por usuarioId).
 */
public class RegistroIncompletoException extends RuntimeException {

    public RegistroIncompletoException(Throwable causa) {
        super("No pudimos terminar de crear tu cuenta. Probá de nuevo en unos minutos con el mismo email "
                + "y contraseña: vamos a retomar el registro donde quedó.", causa);
    }
}
