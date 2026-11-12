package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.AuthClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.RolInterno;
import ar.edu.utn.frba.ddsi.ssr.dto.request.CuentaInternaForm;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CuentaInterna;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.session.SesionUsuario;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

/**
 * Cuentas internas (pantalla P35): personas administradoras y choferes. Solo ADMIN (RolInterceptor y auth).
 *
 * <p>El listado y el alta están en la misma página: el formulario es corto (nombre, email y rol) y así se ve enseguida
 * la cuenta nueva. La contraseña la genera auth y le llega a la persona por email, por eso no se pide ni se muestra.</p>
 */
@Controller
@RequestMapping("/admin/cuentas")
public class AdminCuentaController {

    private static final String VISTA = "admin/cuentas";
    private static final String LISTADO = "redirect:/admin/cuentas";
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de autenticación. Probá de nuevo en unos minutos.";

    private final AuthClient authClient;

    public AdminCuentaController(AuthClient authClient) {
        this.authClient = authClient;
    }

    @GetMapping
    public String listado(Model model, @SessionAttribute(SesionUsuario.ATRIBUTO) SesionUsuario usuario) {
        return mostrar(model, new CuentaInternaForm(), usuario);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") CuentaInternaForm form, BindingResult validacion, Model model,
                        @SessionAttribute(SesionUsuario.ATRIBUTO) SesionUsuario usuario, RedirectAttributes redirect) {
        if (validacion.hasErrors()) {
            return mostrar(model, form, usuario);
        }
        try {
            CuentaInterna creada = authClient.crearCuentaInterna(form);
            redirect.addFlashAttribute("exito", "Cuenta de " + creada.nombreVisible() + " creada. Le enviamos por email "
                    + "su usuario y una contraseña temporal.");
            return LISTADO;
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return mostrar(model, form, usuario);
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable UUID id, @RequestParam("nombre") String nombre, RedirectAttributes redirect) {
        try {
            authClient.eliminarCuentaInterna(id);
            redirect.addFlashAttribute("exito", "Cuenta de " + nombre + " eliminada. Ya no puede ingresar.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return LISTADO;
    }

    private String mostrar(Model model, CuentaInternaForm form, SesionUsuario usuario) {
        model.addAttribute("form", form);
        model.addAttribute("roles", RolInterno.values());
        model.addAttribute("yo", usuario.id());
        List<CuentaInterna> cuentas = List.of();
        try {
            cuentas = authClient.cuentasInternas(null);
        } catch (OperacionRechazadaException e) {
            model.addAttribute("errorListado", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("errorListado", SIN_SERVICIO);
        }
        model.addAttribute("administradores", cuentas.stream().filter(c -> c.rol() == RolInterno.ADMIN).toList());
        model.addAttribute("choferes", cuentas.stream().filter(c -> c.rol() == RolInterno.CHOFER).toList());
        return VISTA;
    }
}
