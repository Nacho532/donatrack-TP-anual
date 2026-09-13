package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "mision")
public class Mision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private int orden;

    @Column
    private String nombre;
    private CondicionMision condicionMision;
}
