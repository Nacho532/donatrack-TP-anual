package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class Categoria {

    private Long id;
    private String nombre;
    private String descripcion;
    private boolean requiereEstado;
    private boolean esPerecedero;
    private List<Subcategoria> subcategorias;

    public Categoria() {
        this.subcategorias = new ArrayList<>();
    }

    public Categoria(String nombre, String descripcion, boolean requiereEstado, boolean esPerecedero) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.requiereEstado = requiereEstado;
        this.subcategorias = new ArrayList<>();
        this.esPerecedero = esPerecedero;
    }

    public void agregarSubcategoria(Subcategoria subcategoria) {
        this.subcategorias.add(subcategoria);
    }
}
