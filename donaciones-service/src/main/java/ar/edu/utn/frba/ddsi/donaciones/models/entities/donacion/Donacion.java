package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "donacion")
public class Donacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "subcategoria_id", nullable = false)
    private Subcategoria subcategoria;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "valor", column = @Column(name = "cantidad_valor")),
            @AttributeOverride(name = "unidad", column = @Column(name = "cantidad_unidad"))
    })
    private Cantidad cantidad;  // Contiene: valor + unidad

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoDonacion estado;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_vencimiento", nullable = true)
    private LocalDate fechaVencimiento;

    @Column(name = "descripcion", nullable = true)
    private String descripcion;

    public Donacion(Subcategoria subcategoria, Cantidad cantidad, EstadoDonacion estado, LocalDateTime fechaRegistro, LocalDate fechaVencimiento, String descripcion) {
        this.subcategoria = subcategoria;
        this.cantidad = cantidad;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
        this.fechaVencimiento = fechaVencimiento;
        this.descripcion = descripcion;
    }

    public void cambiarEstado(EstadoDonacion nuevoEstado, String motivo) {
        // Implementar cambio de estado
    }

    public String getUnidad() {
        return cantidad != null ? cantidad.getUnidad().toString() : null;
    }

    public boolean estaVencida() {
        return fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now());
    }
}