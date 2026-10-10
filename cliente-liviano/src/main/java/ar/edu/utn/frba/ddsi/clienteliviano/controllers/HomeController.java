package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.FotoEntregaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.services.DonacionClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.EntidadClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.LogisticaClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class HomeController {
    private final DonacionClientService donacionClientService;
    private final EntidadClientService entidadClientService;
    private final LogisticaClientService logisticaClientService;

    public HomeController(DonacionClientService donacionClientService,
                          EntidadClientService entidadClientService,
                          LogisticaClientService logisticaClientService) {
        this.donacionClientService = donacionClientService;
        this.entidadClientService = entidadClientService;
        this.logisticaClientService = logisticaClientService;
    }

    @GetMapping("/")
    public String index(Model model){
        model.addAttribute("donacionesDestacadas", donacionClientService.obtenerDonacionesDestacadas());
        return "publico/index";
    }

    @GetMapping("/fotos-donaciones")
    public String fotosDonaciones(Model model) {
        // Una llamada por entidad distinta, no por entrega
        Map<Long, EntidadBeneficiariaDTO> entidades = new HashMap<>();

        List<FotoEntregaDTO> fotos = logisticaClientService.obtenerEntregasConFotos().stream()
                .map(e -> {
                    EntidadBeneficiariaDTO entidad = entidades.computeIfAbsent(
                            e.entidadBeneficiariaId(), entidadClientService::obtenerEntidad);
                    return new FotoEntregaDTO(
                            e.fotosRecepcion().getFirst().rutaArchivo(),
                            entidad != null ? entidad.razonSocial() : "Entidad beneficiaria",
                            e.descripcionCarga(),
                            e.fechaEntrega());
                })
                .toList();

        model.addAttribute("fotos", fotos);
        return "publico/fotos-donaciones";
    }
}
