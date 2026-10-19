package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.HealthCheckDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/HealthCheck")
public class HealthController {

    // Cambiado de @RequestMapping genérico a @GetMapping específico para peticiones GET
    @GetMapping
    public HealthCheckDTO healthCheck() {
        return new HealthCheckDTO("UP");
    }
}

