package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import lombok.Getter;

@Getter
public class Foto {
    private String rutaArchivo;
    private String nombre;


    public Foto(String rutaArchivo, String nombre) {
        this.rutaArchivo = rutaArchivo;
        this.nombre = nombre;
    }

}
