package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.AuthClient;
import ar.edu.utn.frba.ddsi.ssr.dto.request.CambioPasswordForm;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Cambiar la contraseña, para cualquier rol (sirve para reemplazar la temporal que llega por email).
 *
 * <p>Una ruta por área (/admin, /donante, /entidad, /chofer + /contrasena): así la protege la regla del área en el
 * RolInterceptor y la página se muestra con el encabezado y el menú de cada rol, como las notificaciones.</p>
 */
@Controller
public class ContrasenaController {

    private static final String VISTA = "comun/contrasena";
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de autenticación. Probá de nuevo en unos minutos.";

    private final AuthClient authClient;

    public ContrasenaController(AuthClient authClient) {
        this.authClient = authClient;
    }

    @GetMapping({"/admin/contrasena", "/donante/contrasena", "/entidad/contrasena", "/chofer/contrasena"})
    public String formulario(HttpServletRequest request, Model model) {
        model.addAttribute("form", new CambioPasswordForm());
        model.addAttribute("area", area(request));
        return VISTA;
    }

    @PostMapping({"/admin/contrasena", "/donante/contrasena", "/entidad/contrasena", "/chofer/contrasena"})
    public String cambiar(@Valid @ModelAttribute("form") CambioPasswordForm form, BindingResult validacion,
                          HttpServletRequest request, Model model, RedirectAttributes redirect) {
        String area = area(request);
        model.addAttribute("area", area);
        if (validacion.hasErrors()) {
            return VISTA;
        }
        try {
            authClient.cambiarPassword(form.getActual(), form.getNueva());
            redirect.addFlashAttribute("exito", "Listo, cambiamos tu contraseña. La vas a usar la próxima vez que ingreses.");
            return "redirect:/" + area + "/contrasena";
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return VISTA;
    }

    /** Primer segmento de la ruta: admin, donante, entidad o chofer (elige encabezado y menú). */
    private static String area(HttpServletRequest request) {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        return ruta.substring(1, ruta.indexOf('/', 1));
    }
}
