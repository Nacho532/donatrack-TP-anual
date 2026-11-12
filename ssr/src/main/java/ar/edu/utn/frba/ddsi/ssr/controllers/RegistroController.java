package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.AuthClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.Genero;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.TipoEntidad;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.ssr.dto.request.ConCuenta;
import ar.edu.utn.frba.ddsi.ssr.dto.request.LoginForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroCuentaForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroEntidadForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroOrganizacionForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroPersonaForm;
import ar.edu.utn.frba.ddsi.ssr.exceptions.EmailYaRegistradoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.RegistroIncompletoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.RegistroRechazadoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.VerificacionPendienteException;
import ar.edu.utn.frba.ddsi.ssr.services.RegistroService;
import ar.edu.utn.frba.ddsi.ssr.session.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.groups.Default;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Registro de donantes (personas y organizaciones) y de entidades beneficiarias (Controlador en MVC). */
@Controller
@RequestMapping("/registro")
public class RegistroController {

    private static final String VISTA_PERSONA = "registro/persona";
    private static final String VISTA_ORGANIZACION = "registro/organizacion";
    private static final String VISTA_ENTIDAD = "registro/entidad";
    private static final String FORM = "form";

    private final RegistroService registroService;
    private final AuthClient authClient;

    public RegistroController(RegistroService registroService, AuthClient authClient) {
        this.registroService = registroService;
        this.authClient = authClient;
    }

    /** Opciones de las listas desplegables, disponibles en todas las vistas de registro. */
    @ModelAttribute
    public void opciones(Model model) {
        model.addAttribute("generos", Genero.values());
        model.addAttribute("tiposEntidad", TipoEntidad.values());
        model.addAttribute("mediosDeContacto", TipoMedioDeContacto.values());
    }

    @GetMapping
    public String elegirTipo() {
        return "registro/index";
    }

    @GetMapping("/persona")
    public String formularioPersona(Model model) {
        model.addAttribute(FORM, new RegistroPersonaForm());
        return VISTA_PERSONA;
    }

    @PostMapping("/persona")
    public String registrarPersona(@Validated({Default.class, ConCuenta.class}) @ModelAttribute(FORM) RegistroPersonaForm form, BindingResult validacion,
                                   Model model, HttpServletRequest request, RedirectAttributes redirect) {
        return procesar(form, validacion, model, request, redirect, VISTA_PERSONA,
                () -> registroService.registrarPersona(form));
    }

    @GetMapping("/organizacion")
    public String formularioOrganizacion(Model model) {
        model.addAttribute(FORM, new RegistroOrganizacionForm());
        return VISTA_ORGANIZACION;
    }

    @PostMapping("/organizacion")
    public String registrarOrganizacion(@Validated({Default.class, ConCuenta.class}) @ModelAttribute(FORM) RegistroOrganizacionForm form, BindingResult validacion,
                                        Model model, HttpServletRequest request, RedirectAttributes redirect) {
        return procesar(form, validacion, model, request, redirect, VISTA_ORGANIZACION,
                () -> registroService.registrarOrganizacion(form));
    }

    @GetMapping("/entidad")
    public String formularioEntidad(Model model) {
        model.addAttribute(FORM, new RegistroEntidadForm());
        return VISTA_ENTIDAD;
    }

    @PostMapping("/entidad")
    public String registrarEntidad(@Validated({Default.class, ConCuenta.class}) @ModelAttribute(FORM) RegistroEntidadForm form, BindingResult validacion,
                                   Model model, HttpServletRequest request, RedirectAttributes redirect) {
        return procesar(form, validacion, model, request, redirect, VISTA_ENTIDAD,
                () -> registroService.registrarEntidad(form));
    }

    /** Mismo manejo para los tres formularios: validar, registrar e iniciar sesión. */
    private String procesar(RegistroCuentaForm form, BindingResult validacion, Model model,
                            HttpServletRequest request, RedirectAttributes redirect, String vista, Runnable registro) {
        if (validacion.hasErrors()) {
            return vista;
        }
        try {
            registro.run();
        } catch (VerificacionPendienteException e) {
            // Ya tenía datos cargados (CSV o depósito): se inicia sesión y se pide el código que llegó por email (F21)
            return iniciarSesion(form, request, redirect, "/donante/verificar");
        } catch (EmailYaRegistradoException e) {
            validacion.rejectValue("email", "duplicado", e.getMessage());
            return vista;
        } catch (RegistroRechazadoException | RegistroIncompletoException e) {
            model.addAttribute("error", e.getMessage());
            return vista;
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", "No pudimos conectarnos. Probá de nuevo en unos minutos.");
            return vista;
        }
        return iniciarSesion(form, request, redirect, null);
    }

    /** La cuenta ya quedó creada: si el inicio de sesión automático falla, se pide ingresar a mano. */
    private String iniciarSesion(RegistroCuentaForm form, HttpServletRequest request, RedirectAttributes redirect, String destino) {
        try {
            SesionUsuario usuario = SesionUsuario.iniciar(request,
                    authClient.login(new LoginForm(form.emailNormalizado(), form.getPassword())), form.emailNormalizado());
            return "redirect:" + (destino != null ? destino : usuario.panel());
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("aviso", "Tu cuenta quedó creada. Ingresá con tu email y contraseña.");
            return "redirect:/ingresar";
        }
    }
}
