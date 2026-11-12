package ar.edu.utn.frba.ddsi.ssr.dto.enums;

/** Roles de las cuentas que da de alta una persona administradora (P35). Los nombres coinciden con auth. */
public enum RolInterno {
    ADMIN("Persona administradora"),
    CHOFER("Chofer");

    private final String etiqueta;

    RolInterno(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
