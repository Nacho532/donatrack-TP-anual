package ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Categoria {

    private Long id;
    private String nombre;
    private String descripcion;
    private boolean requiereEstado;
    private boolean esPerecedero;

    public Categoria(String nombre, String descripcion, boolean requiereEstado, boolean esPerecedero) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.requiereEstado = requiereEstado;
        this.esPerecedero = esPerecedero;
    }
}