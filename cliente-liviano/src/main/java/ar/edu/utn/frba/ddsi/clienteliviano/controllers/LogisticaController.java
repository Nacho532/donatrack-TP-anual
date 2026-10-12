package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.services.LogisticaClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.SesionUsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/logistica")
public class LogisticaController {

    private final LogisticaClientService logisticaClientService;
    private final SesionUsuarioService sesionUsuarioService;

    public LogisticaController(LogisticaClientService logisticaClientService,
                               SesionUsuarioService sesionUsuarioService) {
        this.logisticaClientService = logisticaClientService;
        this.sesionUsuarioService = sesionUsuarioService;
    }

    @GetMapping("/tracking")
    public String verTracking(Model model) {
        model.addAttribute("camiones", logisticaClientService.obtenerEntregasActivasDelDonante(sesionUsuarioService.usuarioId()));
        return "donante/tracking";
    }
}
