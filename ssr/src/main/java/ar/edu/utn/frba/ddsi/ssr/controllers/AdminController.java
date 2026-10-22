package ar.edu.utn.frba.ddsi.ssr.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Inicio del panel de la persona administradora (acceso controlado por RolInterceptor). */
@Controller
public class AdminController {

    @GetMapping("/admin")
    public String inicio() {
        return "admin/inicio";
    }
}
