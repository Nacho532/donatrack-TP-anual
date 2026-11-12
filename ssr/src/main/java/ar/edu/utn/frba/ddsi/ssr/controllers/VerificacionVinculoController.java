package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Confirmar el email para vincular la cuenta nueva con los datos que UTN Solidaria ya tenía (F21). Se llega después del
 * registro (ya con sesión) o desde el panel si la cuenta todavía no tiene perfil. Bajo /donante: lo protege la regla
 * del área (DONANTE) y donaciones toma la cuenta del token.
 */
@Controller
@RequestMapping("/donante/verificar")
public class VerificacionVinculoController {

    private static final String VISTA = "donante/verificar";
    private static final String SIN_SERVICIO = "No pudimos conectarnos. Probá de nuevo en unos minutos.";

    private final DonacionesClient donacionesClient;

    public VerificacionVinculoController(DonacionesClient donacionesClient) {
        this.donacionesClient = donacionesClient;
    }

    @GetMapping
    public String formulario() {
        return VISTA;
    }

    @PostMapping
    public String verificar(@RequestParam(name = "codigo", required = false) String codigo, Model model,
                            RedirectAttributes redirect) {
        String limpio = codigo == null ? "" : codigo.replaceAll("\\s", "");
        if (!limpio.matches("\\d{6}")) {
            model.addAttribute("error", "El código tiene 6 números.");
            return VISTA;
        }
        try {
            donacionesClient.verificarVinculo(limpio);
            redirect.addFlashAttribute("exito", "¡Listo! Vinculamos tu cuenta con tus datos de donante.");
            return "redirect:/donante";
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return VISTA;
    }

    @PostMapping("/reenviar")
    public String reenviar(RedirectAttributes redirect) {
        try {
            donacionesClient.reenviarCodigoVinculo();
            redirect.addFlashAttribute("exito", "Te enviamos un código nuevo. El anterior ya no sirve.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return "redirect:/donante/verificar";
    }
}
