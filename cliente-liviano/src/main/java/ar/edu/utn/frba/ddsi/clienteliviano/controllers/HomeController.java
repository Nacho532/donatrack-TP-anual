package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.services.DonacionClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final DonacionClientService donacionClientService;

    public HomeController(DonacionClientService donacionClientService) {
        this.donacionClientService = donacionClientService;
    }

    @GetMapping("/")
    public String index(Model model){
        model.addAttribute("donacionesDestacadas", donacionClientService.obtenerDonacionesDestacadas());
        return "publico/index";
    }
}
