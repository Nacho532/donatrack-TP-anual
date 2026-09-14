package ar.edu.utn.frba.ddsi.incentivos.models.categorias;

import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "categoria")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "orden")
    private int orden;

    @Column(name = "nombre")
    private String nombre;

    @OneToMany(mappedBy = "categoria")
    @OrderBy("orden ASC")
    private List<Mision> misiones;
}
