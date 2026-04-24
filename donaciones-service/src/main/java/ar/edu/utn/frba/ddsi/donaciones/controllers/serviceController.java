package ar.edu.utn.frba.ddsi.donaciones.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ar.edu.utn.frba.ddsi.donaciones.controllers.HealthCheckReponse;

@RestController
public class serviceController {

    @RequestMapping("/HealthCheck")
    public HealthCheckReponse healthCheck(){
        return new HealthCheckReponse("Hola desde el servicio de Donaciones");
    }
}
