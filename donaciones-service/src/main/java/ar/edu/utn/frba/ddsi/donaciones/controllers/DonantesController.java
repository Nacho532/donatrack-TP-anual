package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecidosDonante;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import lombok.Getter;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones-service/donantes")
public class DonantesController {

    // Crear interface de DonanteService, crear en services
    private final DonanteService donantesService;

    public DonantesController(DonanteService donantesService) {
        this.donantesService = donantesService;
    }

    @GetMapping("/{id}")
    // DonanteResponse va a representar un DTO
    // mouse en DonanteResponse -> more actions -> create record -> mover al package dto
    public DonanteResponse getById(@PathVariable Long id) {
        return this.donantesService.getById(id);
    }

    @PostMapping
    public DonanteResponse registrarDonante(@RequestBody DatosRecidosDonante donante){
        return null;
    }

}
