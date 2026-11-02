package ar.edu.utn.frba.ddsi.incentivos.models.categorias;

import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Categoría de donante: Colaborador, Sostenedor o Transformador. Se sube completando sus misiones,
 * que se hacen en orden: la lista está ordenada (columna "posicion") y la misión N se desbloquea al
 * completar la N-1.
 */
@Entity
@Table(name = "categoria")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 1 = Colaborador, 2 = Sostenedor, 3 = Transformador. */
    @Column(nullable = false, unique = true)
    private int orden;

    @Column(nullable = false, unique = true)
    private String nombre;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    @OrderColumn(name = "posicion")
    private List<Mision> misiones = new ArrayList<>();

    public Categoria(int orden, String nombre, List<Mision> misiones) {
        this.orden = orden;
        this.nombre = nombre;
        this.misiones = new ArrayList<>(misiones);
    }

    /** La misión en la posición dada, o vacío si ya no quedan (se completó la categoría). */
    public Optional<Mision> misionEn(int posicion) {
        return posicion >= 0 && posicion < misiones.size() ? Optional.of(misiones.get(posicion)) : Optional.empty();
    }

    public int cantidadDeMisiones() {
        return misiones.size();
    }
}
