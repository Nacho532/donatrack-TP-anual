package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.Genero;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.TipoEntidad;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.ssr.dto.request.DonanteRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroCuentaForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroOrganizacionForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroPersonaForm;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonanteResumen;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.function.Supplier;

/**
 * Buscar y registrar donantes en el depósito (pantalla P25, req. UI 15). Solo ADMIN.
 *
 * <p>Los formularios son los mismos del registro público, validados sin la contraseña (grupo Default):
 * la cuenta y la contraseña temporal las genera auth, y el donante las recibe en el correo de bienvenida.</p>
 */
@Controller
@RequestMapping("/admin/donantes")
public class AdminDonanteController {

    private static final String VISTA_BUSQUEDA = "admin/donantes";
    private static final String VISTA_ALTA = "admin/donante-nuevo";
    private static final String FORM = "form";
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.";

    private final DonacionesClient donacionesClient;

    public AdminDonanteController(DonacionesClient donacionesClient) {
        this.donacionesClient = donacionesClient;
    }

    @ModelAttribute
    public void opciones(Model model) {
        model.addAttribute("generos", Genero.values());
        model.addAttribute("tiposEntidad", TipoEntidad.values());
        model.addAttribute("mediosDeContacto", TipoMedioDeContacto.values());
    }

    /** Buscador por email, DNI o CUIT. Sin término solo muestra el formulario. */
    @GetMapping
    public String buscar(@RequestParam(name = "q", required = false) String termino, Model model) {
        String q = termino == null ? "" : termino.trim();
        model.addAttribute("q", q);
        if (!q.isEmpty()) {
            try {
                model.addAttribute("resultados", donacionesClient.buscarDonantes(q));
            } catch (OperacionRechazadaException e) {
                model.addAttribute("error", e.getMessage());
            } catch (ServicioNoDisponibleException e) {
                model.addAttribute("error", SIN_SERVICIO);
            }
        }
        return VISTA_BUSQUEDA;
    }

    /** Formulario de alta. Si viene de una búsqueda sin resultados, completa el email o el documento buscado. */
    @GetMapping("/nuevo")
    public String formulario(@RequestParam(name = "tipo", defaultValue = "persona") String tipo,
                             @RequestParam(name = "q", required = false) String buscado, Model model) {
        boolean organizacion = "organizacion".equals(tipo);
        RegistroCuentaForm form = organizacion ? new RegistroOrganizacionForm() : new RegistroPersonaForm();
        if (buscado != null && !buscado.isBlank()) {
            String valor = buscado.trim();
            if (valor.contains("@")) {
                form.setEmail(valor);
            } else if (form instanceof RegistroPersonaForm persona) {
                persona.setDocumento(valor);
            } else {
                ((RegistroOrganizacionForm) form).setCuit(valor);
            }
        }
        return mostrarAlta(model, organizacion, form);
    }

    @PostMapping("/nuevo/persona")
    public String registrarPersona(@Validated @ModelAttribute(FORM) RegistroPersonaForm form, BindingResult validacion,
                                   Model model, RedirectAttributes redirect) {
        return registrar(model, redirect, validacion, false, form, () -> form.aDonanteRequest(null));
    }

    @PostMapping("/nuevo/organizacion")
    public String registrarOrganizacion(@Validated @ModelAttribute(FORM) RegistroOrganizacionForm form,
                                        BindingResult validacion, Model model, RedirectAttributes redirect) {
        return registrar(model, redirect, validacion, true, form, () -> form.aDonanteRequest(null));
    }

    /** Alta común: valida, llama a donaciones y vuelve al buscador mostrando al donante nuevo. */
    private String registrar(Model model, RedirectAttributes redirect, BindingResult validacion, boolean organizacion,
                             RegistroCuentaForm form, Supplier<DonanteRequest> request) {
        if (validacion.hasErrors()) {
            return mostrarAlta(model, organizacion, form);
        }
        try {
            DonanteResumen creado = donacionesClient.crearDonanteEnDeposito(request.get());
            redirect.addFlashAttribute("exito", "Registraste a " + creado.nombre()
                    + ". Le enviamos un correo a " + form.emailNormalizado() + " con su usuario y una contraseña temporal.");
            redirect.addAttribute("q", form.emailNormalizado());
            return "redirect:/admin/donantes";
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return mostrarAlta(model, organizacion, form);
    }

    private static String mostrarAlta(Model model, boolean organizacion, RegistroCuentaForm form) {
        model.addAttribute("organizacion", organizacion);
        model.addAttribute(FORM, form);
        return VISTA_ALTA;
    }
}
