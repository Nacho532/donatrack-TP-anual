package ar.edu.utn.frba.ddsi.ssr.dto.response;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.RolInterno;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

/** Cuenta ADMIN o CHOFER según GET /auth/cuentas-internas. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CuentaInterna(UUID id, String nombre, String email, RolInterno rol) {

    /** Lo que se muestra en listas y selectores: el nombre o, si no tiene (el admin inicial), el email. */
    public String nombreVisible() {
        return nombre == null || nombre.isBlank() ? email : nombre;
    }
}
