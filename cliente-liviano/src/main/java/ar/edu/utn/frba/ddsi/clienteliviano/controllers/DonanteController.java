package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.services.DonacionClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/donante")
public class DonanteController {

    private final DonacionClientService donacionClientService;

    public DonanteController(DonacionClientService donacionClientService) {
        this.donacionClientService = donacionClientService;
    }

    @GetMapping("/mis-donaciones")
    public String listarDonaciones(Model model) {
        var misDonaciones = donacionClientService.obtenerDonaciones();

        model.addAttribute("donaciones", misDonaciones);

        return "donante/donaciones";
    }

    @GetMapping("/incentivos")
    public String verIncentivos() {
        return "donante/incentivos";
    }
}
