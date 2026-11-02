package ar.edu.utn.frba.ddsi.incentivos.models.actividad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Donación registrada en donaciones-service, tal como la necesita incentivos: quién donó, de qué
 * categoría, cuántos bienes y cuándo. Llega por el evento donaciones.donacion.registrada.
 *
 * <p>El id es el de la donación en donaciones-service (no se genera acá): si el mismo evento llega dos
 * veces, la segunda se reconoce y se ignora.</p>
 */
@Entity
@Table(name = "donacion", indexes = @Index(name = "idx_donacion_donante_fecha", columnList = "donante_id, fecha"))
@Getter
@NoArgsConstructor
public class DonacionRegistrada {

    @Id
    private Long id;

    @Column(name = "donante_id", nullable = false)
    private Long donanteId;

    /** Categoría del bien (Alimentos, Vestimenta...): la que cuenta para la misión de Completitud. */
    @Column(nullable = false)
    private String categoria;

    private String subcategoria;

    @Column(name = "cantidad_bienes", nullable = false)
    private int cantidadBienes;

    @Column(nullable = false)
    private LocalDateTime fecha;

    public DonacionRegistrada(Long id, Long donanteId, String categoria, String subcategoria,
                              int cantidadBienes, LocalDateTime fecha) {
        this.id = id;
        this.donanteId = donanteId;
        this.categoria = categoria;
        this.subcategoria = subcategoria;
        this.cantidadBienes = Math.max(cantidadBienes, 0);
        this.fecha = fecha;
    }
}
