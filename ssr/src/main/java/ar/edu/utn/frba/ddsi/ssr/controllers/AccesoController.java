package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.AuthClient;
import ar.edu.utn.frba.ddsi.ssr.dto.request.LoginForm;
import ar.edu.utn.frba.ddsi.ssr.dto.response.LoginRespuesta;
import ar.edu.utn.frba.ddsi.ssr.exceptions.CredencialesInvalidasException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.session.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/** Inicio y cierre de sesión (Controlador en MVC). */
@Controller
public class AccesoController {

    private static final String VISTA_INGRESAR = "acceso/ingresar";

    private final AuthClient authClient;

    public AccesoController(AuthClient authClient) {
        this.authClient = authClient;
    }

    @GetMapping("/ingresar")
    public String formularioIngresar(Model model) {
        model.addAttribute("loginForm", new LoginForm());
        return VISTA_INGRESAR;
    }

    @PostMapping("/ingresar")
    public String ingresar(@Valid @ModelAttribute("loginForm") LoginForm form, BindingResult validacion,
                           HttpServletRequest request, Model model) {
        if (validacion.hasErrors()) {
            return VISTA_INGRESAR;
        }

        LoginRespuesta respuesta;
        try {
            respuesta = authClient.login(form);
        } catch (CredencialesInvalidasException e) {
            model.addAttribute("error", e.getMessage());
            return VISTA_INGRESAR;
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", "No pudimos conectarnos. Probá de nuevo en unos minutos.");
            return VISTA_INGRESAR;
        }

        // Nuevo id de sesión al autenticarse: evita la fijación de sesión (session fixation)
        HttpSession sesion = request.getSession();
        request.changeSessionId();
        sesion.setAttribute(SesionUsuario.ATRIBUTO,
                new SesionUsuario(respuesta.token(), respuesta.id(), respuesta.rol()));

        // Mientras no existan los paneles por rol, se vuelve a la portada
        return "redirect:/";
    }

    @PostMapping("/salir")
    public String salir(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        return "redirect:/";
    }
}
