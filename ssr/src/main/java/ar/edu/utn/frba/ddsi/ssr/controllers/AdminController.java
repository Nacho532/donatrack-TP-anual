package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CamionEnRuta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonacionEnDeposito;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

/**
 * Dashboard administrativo (pantalla P24, Entrega 3: monitoreo de camiones en tiempo real). Solo ADMIN
 * (RolInterceptor).
 *
 * <p>Arriba, indicadores que llevan a la sección donde se resuelven. Abajo, la flota en ruta: el listado se arma en
 * el servidor (se ve sin JavaScript) y static/js/seguimiento.js lo dibuja en el mapa y lo refresca cada 15 segundos
 * con {@code /admin/flota}. Cada indicador se pide por separado: si un servicio no responde, solo ese queda en "—".</p>
 */
@Controller
public class AdminController {

    private static final ZoneId ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");
    /** Tope de entregas de hoy que se piden para contarlas. */
    private static final int MAX_ENTREGAS_DEL_DIA = 1000;

    private final DonacionesClient donacionesClient;
    private final LogisticaClient logisticaClient;

    public AdminController(DonacionesClient donacionesClient, LogisticaClient logisticaClient) {
        this.donacionesClient = donacionesClient;
        this.logisticaClient = logisticaClient;
    }

    @GetMapping("/admin")
    public String inicio(Model model) {
        try {
            List<DonacionEnDeposito> enDeposito = donacionesClient.listarDonaciones(EstadoDonacion.EN_DEPOSITO, null, null, null);
            model.addAttribute("sinAsignar", enDeposito.stream().filter(d -> !d.vencida()).count());
            model.addAttribute("vencidas", enDeposito.stream().filter(DonacionEnDeposito::vencida).count());
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("sinDonaciones", true);
        }
        try {
            model.addAttribute("entregasHoy", logisticaClient
                    .listarEntregasRealizadas(false, LocalDate.now(ARGENTINA), MAX_ENTREGAS_DEL_DIA).size());
            model.addAttribute("aRevisar", logisticaClient.listarEnRevision().size());
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("sinLogistica", true);
        }
        try {
            model.addAttribute("flota", flotaOrdenada());
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("flota", List.of());
            model.addAttribute("errorFlota", "No pudimos obtener la ubicación de los camiones. Probá de nuevo en unos minutos.");
        }
        return "admin/inicio";
    }

    /** Lo que pide el mapa cada 15 segundos (JSON). Si logística no responde, 503 y el mapa conserva lo último. */
    @GetMapping("/admin/flota")
    @ResponseBody
    public List<CamionEnRuta> flota() {
        try {
            return flotaOrdenada();
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private List<CamionEnRuta> flotaOrdenada() {
        return logisticaClient.flotaEnRuta().stream()
                .sorted(Comparator.comparing(CamionEnRuta::patente, Comparator.nullsLast(String::compareTo)))
                .toList();
    }
}
