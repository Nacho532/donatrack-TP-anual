package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaEnCamino;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.services.EntidadEnSesion;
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
 * Seguimiento de las entregas activas de la entidad (pantalla P23, req. UI 14). Solo ENTIDAD (RolInterceptor en el
 * SSR; en logística, la regla del token y el chequeo de que la entidad sea la de la cuenta).
 *
 * <p>Igual que el dashboard (P24): el listado se arma en el servidor (se ve sin JavaScript) y static/js/seguimiento.js
 * lo dibuja en el mapa y lo refresca cada 15 segundos con {@code /entidad/seguimiento/datos}. Primero lo que llega
 * antes (menos paradas por delante).</p>
 */
@Controller
public class EntidadSeguimientoController {

    private static final String SIN_SERVICIO = "No pudimos obtener la ubicación de los camiones. Probá de nuevo en unos minutos.";

    private final EntidadEnSesion entidadEnSesion;
    private final LogisticaClient logisticaClient;

    public EntidadSeguimientoController(EntidadEnSesion entidadEnSesion, LogisticaClient logisticaClient) {
        this.entidadEnSesion = entidadEnSesion;
        this.logisticaClient = logisticaClient;
    }

    @GetMapping("/entidad/seguimiento")
    public String seguimiento(HttpSession sesion, Model model) {
        model.addAttribute("entregas", List.of());
        try {
            EntidadRespuesta entidad = entidadEnSesion.entidad(sesion).orElse(null);
            if (entidad == null) {
                return "redirect:/entidad";
            }
            model.addAttribute("entregas", enCamino(entidad.id()));
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return "entidad/seguimiento";
    }

    /** Lo que pide el mapa cada 15 segundos (JSON). Si logística no responde, 503 y el mapa conserva lo último. */
    @GetMapping("/entidad/seguimiento/datos")
    @ResponseBody
    public List<EntregaEnCamino> datos(HttpSession sesion) {
        try {
            EntidadRespuesta entidad = entidadEnSesion.entidad(sesion).orElse(null);
            if (entidad == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
            return enCamino(entidad.id());
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private List<EntregaEnCamino> enCamino(Long entidadId) {
        return logisticaClient.enCaminoAEntidad(entidadId).stream()
                .map(EntregaEnCamino::conResumen)
                .sorted(Comparator.comparingLong(EntregaEnCamino::paradasAntes)
                        .thenComparing(EntregaEnCamino::entregaId, Comparator.nullsLast(String::compareTo)))
                .toList();
    }
}
