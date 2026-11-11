package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.IncentivosClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonanteResumen;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.services.DonanteEnSesion;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Incentivos del donante (pantalla P15, req. UI 7 y E2 Analítica y Recompensas): categoría y misiones, insignias
 * (mostrar u ocultar en el perfil público), métricas de actividad y posición en el ranking. Solo persona humana, como
 * pide el TP: la persona jurídica ve un aviso. En incentivos-service, la regla del token y el chequeo de que el
 * donante sea el de la cuenta.
 */
@Controller
@RequestMapping("/donante/incentivos")
public class DonanteIncentivosController {

    /** Meses de evolución que se muestran en el gráfico. */
    static final int MESES = 6;
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de incentivos. Probá de nuevo en unos minutos.";

    private final DonanteEnSesion donanteEnSesion;
    private final IncentivosClient incentivosClient;

    public DonanteIncentivosController(DonanteEnSesion donanteEnSesion, IncentivosClient incentivosClient) {
        this.donanteEnSesion = donanteEnSesion;
        this.incentivosClient = incentivosClient;
    }

    @GetMapping
    public String incentivos(HttpSession sesion, Model model) {
        DonanteResumen donante;
        try {
            donante = donanteEnSesion.donante(sesion).orElse(null);
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("error", "No pudimos cargar tus datos. Probá de nuevo en unos minutos.");
            return "donante/incentivos";
        }
        if (donante == null) {
            return "redirect:/donante";
        }
        model.addAttribute("donante", donante);
        if (!donante.esPersona()) {
            return "donante/incentivos"; // la vista muestra el aviso para personas jurídicas
        }
        model.addAttribute("misiones", incentivosClient.misiones(donante.id()).orElse(null));
        try {
            model.addAttribute("insignias", incentivosClient.insignias(donante.id()));
            model.addAttribute("metricas", incentivosClient.metricas(donante.id(), MESES));
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return "donante/incentivos";
    }

    /** Mostrar u ocultar una insignia en el perfil público (lo ven todos junto a la categoría). */
    @PostMapping("/insignias/{insigniaId}")
    public String cambiarVisibilidad(@PathVariable Long insigniaId, @RequestParam("visible") boolean visible,
                                     HttpSession sesion, RedirectAttributes redirect) {
        try {
            DonanteResumen donante = donanteEnSesion.donante(sesion).orElse(null);
            if (donante == null || !donante.esPersona()) {
                return "redirect:/donante";
            }
            incentivosClient.cambiarVisibilidad(donante.id(), insigniaId, visible);
            redirect.addFlashAttribute("exito", visible ? "La insignia ahora se ve en tu perfil." : "La insignia quedó oculta.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return "redirect:/donante/incentivos#insignias";
    }
}
