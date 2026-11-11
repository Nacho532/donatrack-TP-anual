package ar.edu.utn.frba.ddsi.ssr.services;

import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonanteResumen;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * El donante de quien inició sesión con rol DONANTE. Igual que {@link EntidadEnSesion}: el id del perfil lo da
 * donaciones con GET /donantes/mi-perfil (lo saca del token) y se guarda en la sesión; los datos se piden siempre.
 */
@Component
public class DonanteEnSesion {

    private static final String ATRIBUTO = "donanteId";

    /** Atributo de sesión: true si el donante es persona humana (para mostrar Incentivos en el menú). */
    public static final String HUMANO = "donanteHumano";

    private final DonacionesClient donacionesClient;

    public DonanteEnSesion(DonacionesClient donacionesClient) {
        this.donacionesClient = donacionesClient;
    }

    /** El donante de la cuenta, o vacío si la cuenta no tiene un perfil de donante. */
    public Optional<DonanteResumen> donante(HttpSession sesion) {
        Object id = sesion.getAttribute(ATRIBUTO);
        if (id instanceof Long donanteId) {
            DonanteResumen donante = donacionesClient.obtenerDonante(donanteId);
            sesion.setAttribute(HUMANO, donante.esPersona());
            return Optional.of(donante);
        }
        Optional<DonanteResumen> donante = donacionesClient.miPerfil();
        donante.ifPresent(d -> {
            sesion.setAttribute(ATRIBUTO, d.id());
            sesion.setAttribute(HUMANO, d.esPersona());
        });
        return donante;
    }
}
