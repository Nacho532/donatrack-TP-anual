package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Misión de una categoría. Completarla otorga una insignia con su nombre. */
@Entity
@Table(name = "mision")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Mision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "condicion_id", nullable = false, unique = true)
    private CondicionMision condicion;

    public Mision(String nombre, CondicionMision condicion) {
        this.nombre = nombre;
        this.condicion = condicion;
    }

    public String descripcion() {
        return condicion.descripcion();
    }

    public int objetivo() {
        return condicion.getObjetivo();
    }
}
