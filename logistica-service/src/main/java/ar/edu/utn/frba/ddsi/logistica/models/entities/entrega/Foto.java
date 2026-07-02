package ar.edu.utn.frba.ddsi.logistica.models.entities.entrega;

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
