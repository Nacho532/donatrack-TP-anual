package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonante;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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
    @ResponseStatus(HttpStatus.CREATED)
    public DonanteResponse registrarDonante(@RequestBody DatosRecibidosDonante donante){
        return donantesService.create(donante);
    }

    @PutMapping("/{id}")
    public DonanteResponse actualizarDonante(@PathVariable Long id, @RequestBody DatosRecibidosDonante donanteDto) {
        return this.donantesService.update(id, donanteDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        donantesService.deleteById(id);
    }

}
