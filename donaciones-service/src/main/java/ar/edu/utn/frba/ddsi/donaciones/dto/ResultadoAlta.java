package ar.edu.utn.frba.ddsi.donaciones.dto;

/**
 * Resultado de un alta que puede ser idempotente: el perfil y si se creó en esta llamada.
 * El controller lo traduce a 201 (creado), 200 (ya existía) o 202 (hay un perfil para vincular, pero antes la persona
 * tiene que confirmar su email con el código que se le envió: F21).
 */
public record ResultadoAlta<T>(T perfil, boolean creado, boolean pendienteVerificacion) {

    public static <T> ResultadoAlta<T> nuevo(T perfil) {
        return new ResultadoAlta<>(perfil, true, false);
    }

    public static <T> ResultadoAlta<T> existente(T perfil) {
        return new ResultadoAlta<>(perfil, false, false);
    }

    public static <T> ResultadoAlta<T> pendiente(T perfil) {
        return new ResultadoAlta<>(perfil, false, true);
    }
}
