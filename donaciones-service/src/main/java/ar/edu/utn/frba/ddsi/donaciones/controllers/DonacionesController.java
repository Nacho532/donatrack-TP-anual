package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonante;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonacionesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/donaciones-service/donaciones")
public class DonacionesController {

    private final DonacionService donacionService;

    public DonacionesController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DonacionesResponse registrarDonacion(@RequestBody DatosRecibidosDonaciones request) {
        return this.donacionService.registrarDonacion(request);
    }
}