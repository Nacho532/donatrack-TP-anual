package ar.edu.utn.frba.ddsi.ssr.services;

import ar.edu.utn.frba.ddsi.ssr.clients.EntidadesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * La entidad beneficiaria de quien inició sesión con rol ENTIDAD. La sesión del SSR guarda el id de la cuenta
 * (auth); el de la entidad lo da donaciones con GET /entidades-beneficiarias/mi-entidad, que lo saca del token.
 * El id se guarda en la sesión para no preguntarlo en cada pantalla; los datos se piden siempre (pueden cambiar).
 */
@Component
public class EntidadEnSesion {

    private static final String ATRIBUTO = "entidadId";

    private final EntidadesClient entidadesClient;

    public EntidadEnSesion(EntidadesClient entidadesClient) {
        this.entidadesClient = entidadesClient;
    }

    /** La entidad de la cuenta, o vacío si la cuenta no tiene una entidad registrada. */
    public Optional<EntidadRespuesta> entidad(HttpSession sesion) {
        Object id = sesion.getAttribute(ATRIBUTO);
        if (id instanceof Long entidadId) {
            return Optional.of(entidadesClient.obtenerEntidad(entidadId));
        }
        Optional<EntidadRespuesta> entidad = entidadesClient.miEntidad();
        entidad.ifPresent(e -> sesion.setAttribute(ATRIBUTO, e.id()));
        return entidad;
    }
}
