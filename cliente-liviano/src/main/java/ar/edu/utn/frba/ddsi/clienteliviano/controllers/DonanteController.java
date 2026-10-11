package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.services.DonacionClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.EntidadClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.IncentivoClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/donante")
public class DonanteController {

    private final DonacionClientService donacionClientService;
    private final EntidadClientService entidadClientService;
    private final IncentivoClientService incentivoClientService;

    public DonanteController(DonacionClientService donacionClientService, EntidadClientService entidadClientService, IncentivoClientService incentivoClientService) {
        this.donacionClientService = donacionClientService;
        this.entidadClientService = entidadClientService;
        this.incentivoClientService = incentivoClientService;
    }

    @GetMapping("/mis-donaciones")
    public String listarDonaciones(Model model) {
        var misDonaciones = donacionClientService.obtenerDonaciones();

        model.addAttribute("donaciones", misDonaciones);

        return "donante/donaciones";
    }

    @GetMapping("/entidades")
    public String listarEntidades(Model model) {
        model.addAttribute("entidades", entidadClientService.obtenerTodasLasEntidades());
        return "donante/entidades";
    }
    @GetMapping("/incentivos")
    public String verIncentivos(Model model) {
        model.addAttribute("perfil", incentivoClientService.obtenerPerfilIncentivos());
        return "donante/incentivos";
    }
}
