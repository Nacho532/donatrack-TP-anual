package ar.edu.utn.frba.ddsi.ssr.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Páginas públicas, accesibles sin iniciar sesión (Controlador en MVC). */
@Controller
public class PublicoController {

    /** Email de contacto de la organización; se configura por entorno (SSR_CONTACTO_EMAIL). */
    private final String contactoEmail;

    public PublicoController(@Value("${ssr.legal.contacto-email}") String contactoEmail) {
        this.contactoEmail = contactoEmail;
    }

    @GetMapping("/")
    public String inicio() {
        return "publico/index";
    }

    /** Información legal, privacidad y accesibilidad (P04, req. UI 1.iii). Página estática, no consume servicios. */
    @GetMapping("/legal")
    public String legal(Model model) {
        model.addAttribute("contactoEmail", contactoEmail);
        return "publico/legal";
    }
}
