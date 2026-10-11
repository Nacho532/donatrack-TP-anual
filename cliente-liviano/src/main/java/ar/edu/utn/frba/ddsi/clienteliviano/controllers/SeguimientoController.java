package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/seguimiento/rutas")
public class SeguimientoController {

    @GetMapping("/{rutaId}")
    public String seguimiento(@PathVariable String rutaId, Model model) {
        model.addAttribute("rutaId", rutaId);
        return "seguimiento/ruta";
    }
}