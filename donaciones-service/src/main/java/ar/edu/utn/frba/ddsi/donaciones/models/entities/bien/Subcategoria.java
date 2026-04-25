package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

public class Subcategoria {
    private long id;
    private String nombre;
    private String descripcion;
    private Categoria categoria;


    public Subcategoria(long id, String nombre, String descripcion, Categoria categoria) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
    }
}
