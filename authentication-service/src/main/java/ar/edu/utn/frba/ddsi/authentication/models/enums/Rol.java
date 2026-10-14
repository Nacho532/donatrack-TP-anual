package ar.edu.utn.frba.ddsi.authentication.models.enums;

/**
 * Roles de las personas usuarias de DonaTrack.
 *
 * <p>Cada rol sabe si puede darse de alta por sí mismo desde el registro público.
 * Las personas administradoras y los choferes no se auto-registran: los da de alta
 * una persona administradora (o el usuario inicial, en el caso del primer ADMIN).</p>
 */
public enum Rol {

    DONANTE(true), /** con autoRegistrable verificamos si se puede registrar o no ese tipo de perfil **/
    ENTIDAD(true),
    ADMIN(false),
    /** Conductor de un camión: inicia el recorrido de su ruta (y reporta ubicación si se usa la app móvil). */
    CHOFER(false);

    private final boolean autoRegistrable;

    Rol(boolean autoRegistrable) {
        this.autoRegistrable = autoRegistrable;
    }

    /** Indica si el rol puede registrarse a través de {@code POST /auth/registro}. */
    public boolean esAutoRegistrable() {
        return autoRegistrable;
    }
}
