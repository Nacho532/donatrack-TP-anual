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
public record SesionUsuario(String token, UUID id, String rol, String email) implements Serializable {

    /** Nombre del atributo con el que se guarda en la HttpSession. */
    public static final String ATRIBUTO = "sesionUsuario";

    /**
     * Pantalla de inicio de cada rol, a la que se va después de ingresar.
     * Los roles que todavía no tienen panel vuelven a la portada.
     */
    public String panel() {
        return switch (rol) {
            case "ADMIN" -> "/admin";
            case "ENTIDAD" -> "/entidad";
            case "DONANTE" -> "/donante";
            case "CHOFER" -> "/chofer";
            default -> "/";
        };
    }

    /** Cómo se identifica a la persona en los registros de auditoría (historial de una donación): su email. */
    public String descripcion() {
        return email != null ? email : id.toString();
    }

    /** Guarda la sesión al ingresar o al terminar el registro y la devuelve. */
    public static SesionUsuario iniciar(HttpServletRequest request, LoginRespuesta respuesta, String email) {
        HttpSession sesion = request.getSession();
        // Nuevo id de sesión al autenticarse: evita la fijación de sesión (session fixation)
        request.changeSessionId();
        SesionUsuario usuario = new SesionUsuario(respuesta.token(), respuesta.id(), respuesta.rol(), email);
        sesion.setAttribute(ATRIBUTO, usuario);
        return usuario;
    }
}
