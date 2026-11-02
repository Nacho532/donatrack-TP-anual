package ar.edu.utn.frba.ddsi.incentivos.models.donantes;

import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Estado de incentivos de un donante: su categoría, cuántas misiones de ella completó y desde cuándo
 * corre la misión actual.
 *
 * <p>El id es el del donante en donaciones-service; incentivos no tiene datos personales salvo el
 * nombre, que se usa en el ranking y en la difusión de insignias. El contacto para avisarle lo tiene
 * notificaciones-service.</p>
 */
@Entity
@Table(name = "donante")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Donante {

    @Id
    private Long id;

    private String nombre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(name = "misiones_completadas_en_categoria", nullable = false)
    private int misionesCompletadasEnCategoria;

    /**
     * Momento en que empezó la misión actual: solo cuenta la actividad posterior. Null para un donante
     * que todavía no completó ninguna misión (cuenta toda su actividad).
     */
    @Column(name = "inicio_mision_actual")
    private LocalDateTime inicioMisionActual;

    @OneToMany(mappedBy = "donante", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("obtenidaEn ASC")
    private List<Insignia> insignias = new ArrayList<>();

    private Donante(Long id, String nombre, Categoria categoria) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
    }

    /** Todo donante empieza en la primera categoría, sin misiones completadas. */
    public static Donante nuevo(Long id, String nombre, Categoria primeraCategoria) {
        return new Donante(id, nombre, primeraCategoria);
    }

    /** La misión en curso, o vacío si completó todas las de su categoría y no hay una siguiente. */
    public Optional<Mision> misionActual() {
        return categoria.misionEn(misionesCompletadasEnCategoria);
    }

    public boolean completoSuCategoria() {
        return misionesCompletadasEnCategoria >= categoria.cantidadDeMisiones();
    }

    /**
     * Marca la misión actual como cumplida y le da la insignia. La siguiente misión empieza en
     * {@code cuando}: lo que se usó para cumplir esta no cuenta para la próxima.
     */
    public Insignia completarMisionActual(LocalDateTime cuando) {
        Mision mision = misionActual()
                .orElseThrow(() -> new IllegalStateException("El donante " + id + " no tiene una misión en curso."));
        Insignia insignia = new Insignia(this, mision, cuando);
        insignias.add(insignia);
        misionesCompletadasEnCategoria++;
        inicioMisionActual = cuando;
        return insignia;
    }

    public void subirA(Categoria nuevaCategoria, LocalDateTime cuando) {
        categoria = nuevaCategoria;
        misionesCompletadasEnCategoria = 0;
        inicioMisionActual = cuando;
    }

    public void actualizarNombre(String nombre) {
        if (nombre != null && !nombre.isBlank()) {
            this.nombre = nombre.trim();
        }
    }

    public Optional<Insignia> insignia(Long insigniaId) {
        return insignias.stream().filter(i -> i.getId() != null && i.getId().equals(insigniaId)).findFirst();
    }

    /** Nombre para mostrar: el registrado, o "Donante N" si todavía no llegó ninguno. */
    public String nombreParaMostrar() {
        return nombre != null ? nombre : "Donante " + id;
    }
}
