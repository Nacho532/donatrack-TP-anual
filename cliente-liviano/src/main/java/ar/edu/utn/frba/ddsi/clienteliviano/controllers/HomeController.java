package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.FotoEntregaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.MarcadorImpactoDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.services.DonacionClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.EntidadClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.ImpactoService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.LogisticaClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class HomeController {
    private final DonacionClientService donacionClientService;
    private final EntidadClientService entidadClientService;
    private final LogisticaClientService logisticaClientService;
    private final ImpactoService impactoService;
    
    public HomeController(DonacionClientService donacionClientService,
                          EntidadClientService entidadClientService,
                          LogisticaClientService logisticaClientService, ImpactoService impactoService) {
        this.donacionClientService = donacionClientService;
        this.entidadClientService = entidadClientService;
        this.logisticaClientService = logisticaClientService;
        this.impactoService = impactoService;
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
    @GetMapping("/mapa-impacto")
    public String mapaImpacto() {
        return "publico/mapa-impacto";
    }

    @GetMapping("/mapa-impacto/datos")
    @ResponseBody
    public List<MarcadorImpactoDTO> datosMapaImpacto() {
        return impactoService.obtenerMarcadores();
    }
}
