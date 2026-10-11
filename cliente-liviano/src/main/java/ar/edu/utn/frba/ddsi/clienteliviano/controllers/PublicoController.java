package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PublicoController {

    @GetMapping("/legal")
    public String legal() {
        return "publico/legal";
    }
}
