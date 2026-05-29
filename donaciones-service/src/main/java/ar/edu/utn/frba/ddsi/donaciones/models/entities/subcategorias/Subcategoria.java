package ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Subcategoria {

    private Long id;
    private Categoria categoria;
    private String nombre;
    private String descripcion;

    public Subcategoria(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }
}