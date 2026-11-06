package ar.edu.utn.frba.ddsi.logistica.security;

import ar.edu.utn.frba.ddsi.logistica.infrastructure.DonacionesServiceClient;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Chequeo de dueño para lo que ve un donante: solo sus entregas en camino. Igual que {@link AccesoEntidad}: logística
 * no sabe qué cuenta corresponde a cada donante y se lo pregunta a donaciones-service
 * ({@code GET /donantes/mi-perfil}) con el mismo token. La persona administradora no tiene este límite.
 */
@Component
public class AccesoDonante {

    private final DonacionesServiceClient donaciones;

    public AccesoDonante(DonacionesServiceClient donaciones) {
        this.donaciones = donaciones;
    }

    /**
     * Si quien llama es un donante, exige que {@code donanteId} sea el suyo.
     *
     * @throws ResponseStatusException 403 si es de otro donante; 503 si no se pudo consultar a donaciones
     */
    public void verificar(HttpServletRequest request, Long donanteId) {
        if (!"DONANTE".equals(request.getAttribute(TokenInterceptor.ROL))) {
            return;
        }
        Long propio;
        try {
            propio = donaciones.donanteDelUsuario(request.getHeader(HttpHeaders.AUTHORIZATION));
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        }
        if (propio == null || !propio.equals(donanteId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No corresponde a tu cuenta.");
        }
    }
}
