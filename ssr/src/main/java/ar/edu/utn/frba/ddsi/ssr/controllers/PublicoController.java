package ar.edu.utn.frba.ddsi.ssr.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Páginas públicas, accesibles sin iniciar sesión (Controlador en MVC). */
@Controller
public class PublicoController {

    @GetMapping("/")
    public String inicio() {
        return "publico/index";
    }
}
