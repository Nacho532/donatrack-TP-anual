package ar.edu.utn.frba.ddsi.ssr.session;

import java.io.Serializable;
import java.util.UUID;

/**
 * Datos de la persona que inició sesión, guardados en la sesión HTTP del servidor.
 * El token nunca se envía al navegador: solo viaja del SSR a los servicios.
 */
public record SesionUsuario(String token, UUID id, String rol) implements Serializable {

    /** Nombre del atributo con el que se guarda en la HttpSession. */
    public static final String ATRIBUTO = "sesionUsuario";
}
