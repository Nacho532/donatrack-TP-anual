package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.NotificacionesClient;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Mis notificaciones (pantalla P17, opcional en el TP: los avisos llegan por email, SMS o WhatsApp). La misma bandeja
 * para el donante (/donante/notificaciones) y para la entidad (/entidad/notificaciones): cada una con su menú y su
 * regla del RolInterceptor. notificaciones-service devuelve solo las de la cuenta del token.
 */
@Controller
public class NotificacionesController {

    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de notificaciones. Probá de nuevo en unos minutos.";

    private final NotificacionesClient notificacionesClient;

    public NotificacionesController(NotificacionesClient notificacionesClient) {
        this.notificacionesClient = notificacionesClient;
    }

    @GetMapping("/donante/notificaciones")
    public String delDonante(Model model) {
        return bandeja(model, "donante");
    }

    @GetMapping("/entidad/notificaciones")
    public String deLaEntidad(Model model) {
        return bandeja(model, "entidad");
    }

    /** {@code area} elige el encabezado y el menú lateral (donante o entidad). */
    private String bandeja(Model model, String area) {
        model.addAttribute("area", area);
        model.addAttribute("notificaciones", List.of());
        try {
            model.addAttribute("notificaciones", notificacionesClient.mias());
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return "comun/notificaciones";
    }
}
