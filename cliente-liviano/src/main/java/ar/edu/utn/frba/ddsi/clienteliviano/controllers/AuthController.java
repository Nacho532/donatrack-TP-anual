package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.RegistroDonanteForm;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.RegistroEntidadForm;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.Rol;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.SesionUsuario;
import ar.edu.utn.frba.ddsi.clienteliviano.exceptions.AutenticacionNoDisponibleException;
import ar.edu.utn.frba.ddsi.clienteliviano.exceptions.CredencialesInvalidasException;
import ar.edu.utn.frba.ddsi.clienteliviano.services.AutenticacionService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.RegistroClientService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    public static final String ATRIBUTO_SESION = "sesionUsuario";

    private final AutenticacionService autenticacionService;
    private final RegistroClientService registroClientService;

    public AuthController(AutenticacionService autenticacionService, RegistroClientService registroClientService) {
        this.autenticacionService = autenticacionService;
        this.registroClientService = registroClientService;
    }

    @GetMapping("/login")
    public String login() {
        return "acceso/iniciar-sesion";
    }

    @PostMapping("/login")
    public String iniciarSesion(@RequestParam String email,
                                @RequestParam String password,
                                @RequestParam(defaultValue = "false") boolean recordar,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        try {
            SesionUsuario sesion = autenticacionService.iniciarSesion(email, password, recordar);
            session.setAttribute(ATRIBUTO_SESION, sesion);
            return "redirect:" + panelSegunRol(sesion.rol());
        } catch (CredencialesInvalidasException e) {
            redirectAttributes.addFlashAttribute("mensajeError", "El correo o la contraseña no son correctos.");
        } catch (AutenticacionNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensajeError", "El inicio de sesión todavía no está disponible. Probá más tarde.");
        }
        redirectAttributes.addFlashAttribute("email", email);
        return "redirect:/auth/login";
    }

    @PostMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    public static String  panelSegunRol(Rol rol) {
        return switch (rol) {
            case DONANTE -> "/donante/mis-donaciones";
            case ENTIDAD -> "/entidad/mis-asignaciones";
            case ADMINISTRADOR -> "/admin";
        };
    }
    @GetMapping("/registro")
    public String registro(@RequestParam(defaultValue = "donante") String tipo, Model model) {
        model.addAttribute("tipo", "entidad".equals(tipo) ? "entidad" : "donante");
        if (!model.containsAttribute("donanteForm")) {
            model.addAttribute("donanteForm", new RegistroDonanteForm());
        }
        if (!model.containsAttribute("entidadForm")) {
            model.addAttribute("entidadForm", new RegistroEntidadForm());
        }
        return "acceso/registro";
    }

    @PostMapping("/registro/donante")
    public String registrarDonante(RegistroDonanteForm form, RedirectAttributes redirectAttributes) {
        String error = form.validar();
        if (error != null) {
            form.limpiarPasswords();
            return volverARegistro("donante", "donanteForm", form, error, redirectAttributes);
        }

        Long donanteId;
        try {
            donanteId = registroClientService.crearDonante(form.toRequest());
        } catch (RestClientException e) {
            System.err.println("Error al crear donante: " + e.getMessage());
            form.limpiarPasswords();
            return volverARegistro("donante", "donanteForm", form,
                    "No pudimos registrar tus datos. Revisá que el documento o el correo no estén ya registrados.", redirectAttributes);
        }

        try {
            autenticacionService.registrarUsuario(form.getEmail().trim(), form.getPassword(), Rol.DONANTE, donanteId);
        } catch (RuntimeException e) {
            deshacer(() -> registroClientService.eliminarDonante(donanteId));
            form.limpiarPasswords();
            return volverARegistro("donante", "donanteForm", form, mensajeFalloAutenticacion(e), redirectAttributes);
        }

        return registroExitoso(form.getEmail(), redirectAttributes);
    }

    @PostMapping("/registro/entidad")
    public String registrarEntidad(RegistroEntidadForm form, RedirectAttributes redirectAttributes) {
        String error = form.validar();
        if (error != null) {
            form.limpiarPasswords();
            return volverARegistro("entidad", "entidadForm", form, error, redirectAttributes);
        }

        Long entidadId;
        try {
            entidadId = registroClientService.crearEntidad(form.toRequest());
        } catch (RestClientException e) {
            System.err.println("Error al crear entidad: " + e.getMessage());
            form.limpiarPasswords();
            return volverARegistro("entidad", "entidadForm", form,
                    "No pudimos registrar la entidad. Intentá nuevamente más tarde.", redirectAttributes);
        }

        try {
            autenticacionService.registrarUsuario(form.getEmail().trim(), form.getPassword(), Rol.ENTIDAD, entidadId);
        } catch (RuntimeException e) {
            deshacer(() -> registroClientService.eliminarEntidad(entidadId));
            form.limpiarPasswords();
            return volverARegistro("entidad", "entidadForm", form, mensajeFalloAutenticacion(e), redirectAttributes);
        }

        return registroExitoso(form.getEmail(), redirectAttributes);
    }

    private String volverARegistro(String tipo, String nombreForm, Object form, String error,
                                   RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute(nombreForm, form);
        redirectAttributes.addFlashAttribute("mensajeError", error);
        redirectAttributes.addAttribute("tipo", tipo);
        return "redirect:/auth/registro";
    }

    private String registroExitoso(String email, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("mensajeExito", "¡Listo! Ya podés iniciar sesión.");
        redirectAttributes.addFlashAttribute("email", email.trim());
        return "redirect:/auth/login";
    }

    private String mensajeFalloAutenticacion(RuntimeException e) {
        return e instanceof AutenticacionNoDisponibleException
                ? "El registro todavía no está disponible. Probá más tarde."
                : "No pudimos crear tu usuario. Intentá nuevamente.";
    }

    private void deshacer(Runnable compensacion) {
        try {
            compensacion.run();
        } catch (RestClientException e) {
            System.err.println("No se pudo deshacer el alta: " + e.getMessage());
        }
    }
}