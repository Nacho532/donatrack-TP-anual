package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import lombok.Getter;

@Getter
public class Subcategoria {
    private String nombre;
    private String descripcion;

    public Subcategoria(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }
}
