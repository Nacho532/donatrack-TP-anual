package ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "subcategoria")
public class Subcategoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "categoria_id",nullable = false)
    private Categoria categoria;

    @Column(name = "nombre", nullable = false,length = 100)
    private String nombre;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    public Subcategoria(String nombre, String descripcion, Categoria categoria) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria=categoria;
    }
}