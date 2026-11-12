package ar.edu.utn.frba.ddsi.logistica.security;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Chequeo de dueño para el chofer: solo ve, inicia y finaliza las rutas que tiene asignadas. A diferencia de la entidad
 * y del donante, no hace falta preguntarle a nadie: la ruta guarda el id de la cuenta del chofer (el sub del token).
 * La persona administradora no tiene este límite.
 */
@Component
public class AccesoChofer {

    public static final String CHOFER = "CHOFER";

    /** @throws ResponseStatusException 403 si quien llama es un chofer y la ruta no es suya */
    public void verificar(HttpServletRequest request, Ruta ruta) {
        if (esChofer(request) && !ruta.esDelChofer((String) request.getAttribute(TokenInterceptor.USUARIO_ID))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La ruta no está asignada a tu cuenta.");
        }
    }

    public boolean esChofer(HttpServletRequest request) {
        return CHOFER.equals(request.getAttribute(TokenInterceptor.ROL));
    }

    public String usuario(HttpServletRequest request) {
        return (String) request.getAttribute(TokenInterceptor.USUARIO_ID);
    }
}
