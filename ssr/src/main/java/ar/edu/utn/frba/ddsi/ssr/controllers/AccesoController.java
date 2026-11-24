package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.AuthClient;
import ar.edu.utn.frba.ddsi.ssr.dto.request.LoginForm;
import ar.edu.utn.frba.ddsi.ssr.dto.response.LoginRespuesta;
import ar.edu.utn.frba.ddsi.ssr.exceptions.CredencialesInvalidasException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.session.SesionUsuario;
import ar.edu.utn.frba.ddsi.ssr.services.LimitadorDeIngresos;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Inicio y cierre de sesión (Controlador en MVC). */
@Controller
public class AccesoController {

    private static final String VISTA_INGRESAR = "acceso/ingresar";

    private final AuthClient authClient;
    private final LimitadorDeIngresos limitador;

    public AccesoController(AuthClient authClient, LimitadorDeIngresos limitador) {
        this.authClient = authClient;
        this.limitador = limitador;
    }

    @GetMapping("/ingresar")
    public String formularioIngresar(@RequestParam(name = "motivo", required = false) String motivo, Model model) {
        model.addAttribute("loginForm", new LoginForm());
        // Llegó desde una página privada sin sesión (RolInterceptor): se avisa por qué está acá
        if ("sesion".equals(motivo) && !model.containsAttribute("aviso")) {
            model.addAttribute("aviso", "Esa página es solo para usuarios registrados. Iniciá sesión para continuar.");
        }
        return VISTA_INGRESAR;
    }

    @PostMapping("/ingresar")
    public String ingresar(@Valid @ModelAttribute("loginForm") LoginForm form, BindingResult validacion,
                           HttpServletRequest request, HttpServletResponse response, Model model) {
        if (validacion.hasErrors()) {
            return VISTA_INGRESAR;
        }

        // Rate limiting (E6): demasiados intentos fallidos desde la misma IP → 429 hasta que pase la ventana
        String ip = request.getRemoteAddr();
        long espera = limitador.minutosDeEspera(ip);
        if (espera > 0) {
            response.setStatus(429);
            model.addAttribute("error", "Hubo demasiados intentos fallidos. Esperá " + espera
                    + (espera == 1 ? " minuto" : " minutos") + " y probá de nuevo.");
            return VISTA_INGRESAR;
        }

        LoginRespuesta respuesta;
        try {
            respuesta = authClient.login(form);
        } catch (CredencialesInvalidasException e) {
            limitador.registrarFallido(ip);
            model.addAttribute("error", e.getMessage());
            return VISTA_INGRESAR;
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", "No pudimos conectarnos. Probá de nuevo en unos minutos.");
            return VISTA_INGRESAR;
        }

        limitador.registrarExitoso(ip);
        // Cada rol va a su panel (ver SesionUsuario.panel)
        return "redirect:" + SesionUsuario.iniciar(request, respuesta, form.getEmail().trim().toLowerCase(java.util.Locale.ROOT)).panel();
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
