package ar.edu.utn.frba.ddsi.incentivos.repositories.jpaImpl.Entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "donante")
public class DonanteEntity {
    @Id
    private UUID id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "medio_contacto")
    private String medioContacto;

    @Column(name = "contacto")
    private String contacto;

    @Column(name = "misiones_completadas_en_categoria")
    private int misionesCompletadasEnCategoria;
}
