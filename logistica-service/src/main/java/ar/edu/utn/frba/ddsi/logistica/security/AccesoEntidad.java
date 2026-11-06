package ar.edu.utn.frba.ddsi.logistica.security;

import ar.edu.utn.frba.ddsi.logistica.infrastructure.DonacionesServiceClient;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Chequeo de dueño para lo que ve o hace una entidad beneficiaria: solo sus entregas y sus donaciones pendientes.
 *
 * <p>El token dice el rol y la cuenta, pero logística no guarda a qué entidad corresponde cada cuenta: se lo pregunta
 * a donaciones-service ({@code GET /entidades-beneficiarias/mi-entidad}) con el mismo token. La persona
 * administradora y el chofer no tienen este límite (la regla del {@link TokenInterceptor} ya decidió si pueden).</p>
 */
@Component
public class AccesoEntidad {

    private final DonacionesServiceClient donaciones;

    public AccesoEntidad(DonacionesServiceClient donaciones) {
        this.donaciones = donaciones;
    }

    /**
     * Si quien llama es una entidad, exige que {@code entidadId} sea la suya.
     *
     * @throws ResponseStatusException 403 si es de otra entidad; 503 si no se pudo consultar a donaciones
     */
    public void verificar(HttpServletRequest request, Long entidadId) {
        if (!"ENTIDAD".equals(request.getAttribute(TokenInterceptor.ROL))) {
            return;
        }
        Long propia;
        try {
            propia = donaciones.entidadDelUsuario(request.getHeader(HttpHeaders.AUTHORIZATION));
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        }
        if (propia == null || !propia.equals(entidadId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No corresponde a tu entidad.");
        }
    }
}
