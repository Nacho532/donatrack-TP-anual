package ar.edu.utn.frba.ddsi.ssr.session;

import ar.edu.utn.frba.ddsi.ssr.dto.response.LoginRespuesta;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.Serializable;
import java.util.UUID;

/**
 * Datos de la persona que inició sesión, guardados en la sesión HTTP del servidor.
 * El token nunca se envía al navegador: solo viaja del SSR a los servicios.
 */
public record SesionUsuario(String token, UUID id, String rol) implements Serializable {

    /** Nombre del atributo con el que se guarda en la HttpSession. */
    public static final String ATRIBUTO = "sesionUsuario";

    /** Guarda la sesión al ingresar o al terminar el registro. */
    public static void iniciar(HttpServletRequest request, LoginRespuesta respuesta) {
        HttpSession sesion = request.getSession();
        // Nuevo id de sesión al autenticarse: evita la fijación de sesión (session fixation)
        request.changeSessionId();
        sesion.setAttribute(ATRIBUTO, new SesionUsuario(respuesta.token(), respuesta.id(), respuesta.rol()));
    }
}
