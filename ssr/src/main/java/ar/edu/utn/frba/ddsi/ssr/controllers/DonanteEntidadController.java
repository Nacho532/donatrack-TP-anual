package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.EntidadesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.NecesidadResumen;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

/**
 * Entidades beneficiarias para el donante (req. UI 6): listado con buscador (P13) y detalle con sus necesidades
 * abiertas (P14). Solo DONANTE (RolInterceptor);
 * la persona administradora tiene su propia gestión de entidades (P34).
 *
 * <p>Va bajo /donante para compartir el menú y la regla de acceso del panel del donante.</p>
 */
@Controller
@RequestMapping("/donante/entidades")
public class DonanteEntidadController {

    private static final int MAX_BUSQUEDA = 100;
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.";

    private final EntidadesClient entidadesClient;

    public DonanteEntidadController(EntidadesClient entidadesClient) {
        this.entidadesClient = entidadesClient;
    }

    /** Buscador por nombre (formulario GET, sin JavaScript); donaciones filtra y ordena por razón social. */
    @GetMapping
    public String listado(@RequestParam(name = "q", required = false) String q, Model model) {
        String busqueda = q == null ? "" : q.strip();
        if (busqueda.length() > MAX_BUSQUEDA) {
            busqueda = busqueda.substring(0, MAX_BUSQUEDA);
        }
        model.addAttribute("q", busqueda);
        model.addAttribute("entidades", List.of());
        try {
            model.addAttribute("entidades", entidadesClient.resumenEntidades(busqueda));
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return "donante/entidades";
    }

    /**
     * Detalle (P14): datos públicos de la entidad (sin teléfono ni representantes) y sus necesidades abiertas, primero
     * las extraordinarias (tienen fecha límite) y después las menos cubiertas.
     */
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("entidad", entidadesClient.obtenerEntidad(id));
            List<NecesidadResumen> necesidades = entidadesClient.listarNecesidades(id);
            model.addAttribute("necesidades", necesidades.stream().filter(NecesidadResumen::activa)
                    .sorted(Comparator.comparing((NecesidadResumen n) -> !n.extraordinaria())
                            .thenComparingInt(NecesidadResumen::porcentaje))
                    .toList());
            model.addAttribute("cubiertas", necesidades.stream().filter(n -> "SATISFECHA".equals(n.estado())).count());
            return "donante/entidad";
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", "No encontramos esa entidad.");
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return "redirect:/donante/entidades";
    }
}
