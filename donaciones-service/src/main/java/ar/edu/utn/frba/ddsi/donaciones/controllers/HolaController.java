package ar.edu.utn.frba.ddsi.donaciones.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Requerimiento de implementación 7 (Entrega 1): un endpoint simple que responde por GET con un saludo. Público. */
@RestController
public class HolaController {

    @GetMapping(value = "/donaciones-service/hola", produces = "text/plain;charset=UTF-8")
    public String hola() {
        return "Hola desde el servicio de Donaciones.";
    }
}
