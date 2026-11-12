package ar.edu.utn.frba.ddsi.ssr.exceptions;

/**
 * Donaciones encontró un perfil sin cuenta con el mismo documento y email (importado o cargado en el depósito) y
 * respondió 202: le mandó un código al email y la cuenta se vincula cuando la persona lo confirma (F21).
 */
public class VerificacionPendienteException extends RuntimeException {

    public VerificacionPendienteException() {
        super("Te enviamos un código a tu email para vincular tus datos.");
    }
}
