package ar.edu.utn.frba.ddsi.logistica.security;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.RutaRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.bson.types.ObjectId;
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

    private final RutaRepository rutaRepository;

    public AccesoChofer(RutaRepository rutaRepository) {
        this.rutaRepository = rutaRepository;
    }

    /** @throws ResponseStatusException 403 si quien llama es un chofer y la ruta no es suya */
    public void verificar(HttpServletRequest request, Ruta ruta) {
        if (esChofer(request) && !ruta.esDelChofer((String) request.getAttribute(TokenInterceptor.USUARIO_ID))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La ruta no está asignada a tu cuenta.");
        }
    }

    /**
     * Para informar una entrega fallida: si quien llama es un chofer, la entrega tiene que estar en una ruta suya en
     * curso (iniciada).
     *
     * @throws ResponseStatusException 403 si no lo está
     */
    public void verificarEntrega(HttpServletRequest request, ObjectId entregaId) {
        if (!esChofer(request)) {
            return;
        }
        boolean suya = rutaRepository.findByChoferId(usuario(request)).stream()
                .filter(r -> r.getEstado() == EstadoRuta.INICIADA && r.getEntregas() != null)
                .flatMap(r -> r.getEntregas().stream())
                .anyMatch((Entrega e) -> e != null && entregaId.equals(e.getId()));
        if (!suya) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La entrega no es de una ruta tuya en curso.");
        }
    }

    public boolean esChofer(HttpServletRequest request) {
        return CHOFER.equals(request.getAttribute(TokenInterceptor.ROL));
    }

    public String usuario(HttpServletRequest request) {
        return (String) request.getAttribute(TokenInterceptor.USUARIO_ID);
    }
}
