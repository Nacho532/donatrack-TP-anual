package ar.edu.utn.frba.ddsi.donaciones.models.entities.utils;

import lombok.Getter;

@Getter
public class Representante {
    private String nombre;
    private String correoElectronico;

    public Representante(String nombre, String correoElectronico) {
        this.nombre = nombre;
        this.correoElectronico = correoElectronico;
    }
}
