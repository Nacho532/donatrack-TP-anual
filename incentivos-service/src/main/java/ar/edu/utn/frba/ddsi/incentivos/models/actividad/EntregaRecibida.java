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
 * Donación que una entidad beneficiaria recibió con éxito. Llega por el evento
 * logistica.entrega.exitosa y es lo que cuenta para la misión "Donaciones Exitosas" y para las
 * organizaciones ayudadas de las métricas.
 *
 * <p>El id es el de la donación: una donación se entrega una sola vez, así que un evento repetido
 * se ignora.</p>
 */
@Entity
@Table(name = "entrega_recibida", indexes = @Index(name = "idx_entrega_donante_fecha", columnList = "donante_id, fecha"))
@Getter
@NoArgsConstructor
public class EntregaRecibida {

    @Id
    @Column(name = "donacion_id")
    private Long donacionId;

    @Column(name = "donante_id", nullable = false)
    private Long donanteId;

    @Column(name = "entidad_beneficiaria_id")
    private Long entidadBeneficiariaId;

    @Column(nullable = false)
    private LocalDateTime fecha;

    public EntregaRecibida(Long donacionId, Long donanteId, Long entidadBeneficiariaId, LocalDateTime fecha) {
        this.donacionId = donacionId;
        this.donanteId = donanteId;
        this.entidadBeneficiariaId = entidadBeneficiariaId;
        this.fecha = fecha;
    }
}
