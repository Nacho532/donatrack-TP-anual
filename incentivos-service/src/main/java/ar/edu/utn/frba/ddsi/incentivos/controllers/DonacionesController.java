package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.services.IncentivosService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/donaciones")
@RequiredArgsConstructor
public class DonacionesController {

    private final IncentivosService incentivosService;

    @PostMapping
    public void registrar(@RequestBody CrearDonacionRequest dto) {
        incentivosService.agregarDonacion(dto);
    }
}