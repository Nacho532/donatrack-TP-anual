package ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "descripcion", nullable = false) //!si no aclaramos length toma como max 255 que es el default
    private String descripcion;

    @Column(name = "requiereEstado", nullable = false)
    private boolean requiereEstado;

    @Column(name = "esPerecedero", nullable = false)
    private boolean esPerecedero;

    public Categoria(String nombre, String descripcion, boolean requiereEstado, boolean esPerecedero) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.requiereEstado = requiereEstado;
        this.esPerecedero = esPerecedero;
    }
}