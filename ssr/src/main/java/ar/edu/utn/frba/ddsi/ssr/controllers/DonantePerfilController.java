package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.Genero;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.TipoEntidad;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.ssr.dto.request.PerfilDonanteForm;
import ar.edu.utn.frba.ddsi.ssr.dto.response.PerfilDonante;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Mi perfil del donante (pantalla P18, E1 Gestión de donantes): datos personales o de la organización, medios de
 * contacto y medio preferido, y representantes (persona jurídica). Solo DONANTE; donaciones toma el donante del token
 * ({@code /donantes/mi-perfil}), así no se puede editar el perfil de otro.
 *
 * <p>No se cambian el documento, el tipo de persona ni el email (es el usuario de la cuenta). PRG: al guardar vuelve
 * al formulario con un aviso.</p>
 */
@Controller
@RequestMapping("/donante/perfil")
public class DonantePerfilController {

    private static final String VISTA = "donante/perfil";
    private static final String FORM = "form";
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.";

    private final DonacionesClient donacionesClient;

    public DonantePerfilController(DonacionesClient donacionesClient) {
        this.donacionesClient = donacionesClient;
    }

    @GetMapping
    public String perfil(Model model, RedirectAttributes redirect) {
        try {
            PerfilDonante perfil = donacionesClient.perfilPropio();
            if (perfil == null) {
                return "redirect:/donante";
            }
            return mostrar(model, perfil, PerfilDonanteForm.desde(perfil));
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return "redirect:/donante";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute(FORM) PerfilDonanteForm form, BindingResult validacion,
                          Model model, RedirectAttributes redirect) {
        PerfilDonante perfil;
        try {
            perfil = donacionesClient.perfilPropio();
            if (perfil == null) {
                return "redirect:/donante";
            }
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/donante";
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
            return "redirect:/donante";
        }
        form.validar(perfil.esPersona(), validacion);
        if (validacion.hasErrors()) {
            form.completarFilas();
            return mostrar(model, perfil, form);
        }
        try {
            donacionesClient.actualizarPerfilPropio(form.aRequest(perfil.esPersona()));
            redirect.addFlashAttribute("exito", "Guardamos los cambios de tu perfil.");
            return "redirect:/donante/perfil";
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        form.completarFilas();
        return mostrar(model, perfil, form);
    }

    private String mostrar(Model model, PerfilDonante perfil, PerfilDonanteForm form) {
        model.addAttribute("perfil", perfil);
        model.addAttribute(FORM, form);
        model.addAttribute("generos", Genero.values());
        model.addAttribute("tiposEntidad", TipoEntidad.values());
        model.addAttribute("medios", TipoMedioDeContacto.values());
        return VISTA;
    }
}
