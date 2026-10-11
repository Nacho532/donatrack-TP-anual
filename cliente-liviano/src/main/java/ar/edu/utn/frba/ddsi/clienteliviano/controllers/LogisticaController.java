package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.services.LogisticaClientService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/logistica")
public class LogisticaController {

    private final LogisticaClientService logisticaClientService;
    private final Long donanteActualId;

    public LogisticaController(LogisticaClientService logisticaClientService,
                               @Value("${cliente.donante-actual-id}") Long donanteActualId) {
        this.logisticaClientService = logisticaClientService;
        this.donanteActualId = donanteActualId;
    }

    @GetMapping("/tracking")
    public String verTracking(Model model) {
        model.addAttribute("camiones", logisticaClientService.obtenerEntregasActivasDelDonante(donanteActualId));
        return "donante/tracking";
    }
}
