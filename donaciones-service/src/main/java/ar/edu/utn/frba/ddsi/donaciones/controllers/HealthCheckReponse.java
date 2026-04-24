package ar.edu.utn.frba.ddsi.donaciones.controllers;

import lombok.Getter;

public class HealthCheckReponse {

    @Getter
    String message;

    public HealthCheckReponse(String message) {
        this.message = message;
    }

}
