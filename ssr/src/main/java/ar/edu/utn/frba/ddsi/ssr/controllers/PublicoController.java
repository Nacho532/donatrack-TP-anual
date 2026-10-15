package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Páginas públicas, accesibles sin iniciar sesión (Controlador en MVC). */
@Controller
public class PublicoController {

    private final LogisticaClient logisticaClient;

    public PublicoController(LogisticaClient logisticaClient) {
        this.logisticaClient = logisticaClient;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("entregasDestacadas", logisticaClient.entregasDestacadasDelMes());
        return "publico/index";
    }
}
