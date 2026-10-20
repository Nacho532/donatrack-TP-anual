package ar.edu.utn.frba.ddsi.donaciones.dto;

/**
 * Resultado de un alta que puede ser idempotente: el perfil y si se creó en esta llamada.
 * El controller lo traduce a 201 (creado) o 200 (ya existía o se vinculó un perfil existente).
 */
public record ResultadoAlta<T>(T perfil, boolean creado) {

    public static <T> ResultadoAlta<T> nuevo(T perfil) {
        return new ResultadoAlta<>(perfil, true);
    }

    public static <T> ResultadoAlta<T> existente(T perfil) {
        return new ResultadoAlta<>(perfil, false);
    }
}
