package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.cargarDonacion.CargaDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados.EstadoDonacionState;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados.EstadoDonacionStates;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
@Entity
@Table(name = "donacion_independiente")
public class DonacionIndependiente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cantidad_total", nullable = false)
    private double cantidadTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "unidad", length = 20)
    private UnidadMedida unidad;

    @ManyToOne
    @JoinColumn(name = "subcategoria_id", nullable = false)
    private Subcategoria subcategoria;

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Column(name = "es_nuevo")
    private Boolean esNuevo;

    // Patrón State: el estado actual es un objeto que sabe a qué otros
    // estados puede pasar (ver paquete donacion.estados). Se excluye del
    // @Getter/@Setter de Lombok a propósito: el ÚNICO camino para cambiar
    // de estado es cambiarEstado(...), nunca un setter directo que se
    // salte la validación de la transición.
    // No se persiste el objeto-estado (no tiene datos propios): en la tabla
    // queda su etiqueta en la columna estado_actual y, al cargar la fila,
    // se reconstruye el objeto en reconstruirEstado().
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Transient
    private EstadoDonacionState estadoActual;

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_actual", nullable = false, length = 30)
    private EstadoDonacion estado;

    // Trazabilidad/auditoría: tabla historial_donacion (FK donacion_independiente_id)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donacion_independiente_id", nullable = false)
    @OrderBy("fecha ASC, id ASC")
    @ToString.Exclude
    private List<HistorialDonacion> historial = new ArrayList<>();

    // Bienes físicos agrupados en esta donación: tabla bien (FK donacion_independiente_id)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donacion_independiente_id", nullable = false)
    @ToString.Exclude
    private List<Bien> bienesAsociados = new ArrayList<>();

    // Fotos de la donación: tabla foto (FK donacion_independiente_id)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donacion_independiente_id", nullable = false)
    @ToString.Exclude
    private List<Foto> fotos = new ArrayList<>();

    // Desnormalización: el donante también está en carga_donacion, pero se
    // repite acá para resolver "donaciones de un donante" sin pasar por la carga.
    @ManyToOne
    @JoinColumn(name = "donante_id", nullable = false)
    private PersonaDonante donante;

    // Carga física en la que ingresó esta donación (tabla carga_donacion)
    @ToString.Exclude
    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "carga_donacion_id", nullable = false)
    private CargaDonacion carga;

    @ManyToOne
    @JoinColumn(name = "necesidad_id")
    private Necesidad necesidadConfirmada;

    @Column(name = "fecha_asignacion")
    private LocalDateTime fechaAsignacion;

    @Column(name = "volumen_m3")
    private double volumenM3;

    /** Cuándo se registró en el depósito (F09). Null en las filas anteriores a este campo: se usa el historial. */
    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    public DonacionIndependiente() {
        this.estado = EstadoDonacion.EN_DEPOSITO;
        this.estadoActual = EstadoDonacionStates.of(this.estado);
        this.cantidadTotal = 0.0;
        this.fechaRegistro = LocalDateTime.now(java.time.ZoneId.of("America/Argentina/Buenos_Aires"));
        this.historial = new ArrayList<>();
        this.historial.add(
                new HistorialDonacion(
                        EstadoDonacion.REGISTRADA,
                        EstadoDonacion.EN_DEPOSITO,
                        null,
                        "Admin" //harcodeado, aqui debera ir un usuario en un futuro
                )
        );
    }

    /** Al leer la fila, se vuelve a instanciar el objeto-estado a partir de la etiqueta persistida. */
    @PostLoad
    private void reconstruirEstado() {
        this.estadoActual = EstadoDonacionStates.of(this.estado);
    }

    /** Etiqueta del estado actual (lo que siguen usando DTOs, repositorios y comparaciones). */
    public EstadoDonacion getEstado() {
        return estado;
    }

    public void agregarBien(Bien bien) {
        this.bienesAsociados.add(bien);
        this.cantidadTotal += bien.getCantidad();
    }

    public void agregarFoto(Foto foto) {
        this.fotos.add(foto);
    }

    public void cambiarEstado(EstadoDonacion nuevoEstado, String motivo, String usuarioResponsable) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El nuevo estado no puede ser nulo.");
        }
        if (usuarioResponsable == null || usuarioResponsable.isEmpty()) {
            throw new IllegalArgumentException("El usuario responsable debe ser proporcionado.");
        }

        EstadoDonacion estadoAnterior = this.getEstado();

        // La validación de si la transición es legal (Figura 2 del enunciado)
        // queda delegada al propio objeto-estado: patrón State.
        this.estadoActual = this.estadoActual.transicionar(nuevoEstado);
        this.estado = this.estadoActual.getTipo();

        // Vuelve al depósito (tras una entrega fallida): ya no está asignada a ninguna necesidad. Si no se limpia,
        // sigue figurando en la entidad anterior hasta que se la asigne de nuevo. El historial conserva a quién fue.
        if (this.estado == EstadoDonacion.EN_DEPOSITO) {
            this.necesidadConfirmada = null;
            this.fechaAsignacion = null;
        }

        this.historial.add(new HistorialDonacion(estadoAnterior, nuevoEstado, motivo, usuarioResponsable));
    }
}
