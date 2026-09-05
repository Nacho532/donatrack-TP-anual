package ar.edu.utn.frba.ddsi.logistica.models.entities.entrega;

import dev.morphia.annotations.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
public class Foto {
    private String rutaArchivo;
    private String nombre;

    public Foto() {}

    public Foto(String rutaArchivo, String nombre) {
        this.rutaArchivo = rutaArchivo;
        this.nombre = nombre;
    }
}
