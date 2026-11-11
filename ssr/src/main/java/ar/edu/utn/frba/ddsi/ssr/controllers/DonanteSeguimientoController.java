package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonanteResumen;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaEnCamino;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.services.DonanteEnSesion;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

/**
 * Seguimiento de las entregas activas del donante (pantalla P16, req. UI 9 y E3 Monitoreo). Solo DONANTE
 * (RolInterceptor en el SSR; en logística, la regla del token y el chequeo de que el donante sea el de la cuenta).
 *
 * <p>Igual que el de la entidad (P23) y el dashboard (P24): el listado se arma en el servidor (se ve sin JavaScript)
 * y static/js/seguimiento.js lo dibuja en el mapa y lo refresca cada 15 segundos con
 * {@code /donante/seguimiento/datos}. Una tarjeta por donación en camino; primero lo que llega antes.</p>
 */
@Controller
public class DonanteSeguimientoController {

    private static final String SIN_SERVICIO = "No pudimos obtener la ubicación de los camiones. Probá de nuevo en unos minutos.";

    private final DonanteEnSesion donanteEnSesion;
    private final LogisticaClient logisticaClient;

    public DonanteSeguimientoController(DonanteEnSesion donanteEnSesion, LogisticaClient logisticaClient) {
        this.donanteEnSesion = donanteEnSesion;
        this.logisticaClient = logisticaClient;
    }

    @GetMapping("/donante/seguimiento")
    public String seguimiento(HttpSession sesion, Model model) {
        model.addAttribute("entregas", List.of());
        try {
            DonanteResumen donante = donanteEnSesion.donante(sesion).orElse(null);
            if (donante == null) {
                return "redirect:/donante";
            }
            model.addAttribute("entregas", enCamino(donante.id()));
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return "donante/seguimiento";
    }

    /** Lo que pide el mapa cada 15 segundos (JSON). Si logística no responde, 503 y el mapa conserva lo último. */
    @GetMapping("/donante/seguimiento/datos")
    @ResponseBody
    public List<EntregaEnCamino> datos(HttpSession sesion) {
        try {
            DonanteResumen donante = donanteEnSesion.donante(sesion).orElse(null);
            if (donante == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
            return enCamino(donante.id());
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private List<EntregaEnCamino> enCamino(Long donanteId) {
        return logisticaClient.enCaminoDelDonante(donanteId).stream()
                .map(EntregaEnCamino::conResumenParaDonante)
                .sorted(Comparator.comparingLong(EntregaEnCamino::paradasAntes)
                        .thenComparing(EntregaEnCamino::entregaId, Comparator.nullsLast(String::compareTo)))
                .toList();
    }
}
