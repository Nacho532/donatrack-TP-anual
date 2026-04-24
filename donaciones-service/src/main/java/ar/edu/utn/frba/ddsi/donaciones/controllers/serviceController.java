package ar.edu.utn.frba.ddsi.donaciones.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class serviceController {

    @RequestMapping("/HealthCheck")
    public void healthCheck(){
        System.out.println("Hola desde el servicio de Donaciones.");
    }
}
