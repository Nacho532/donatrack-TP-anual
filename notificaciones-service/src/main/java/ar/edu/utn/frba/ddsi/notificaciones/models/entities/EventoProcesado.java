package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Persistable;

/**
 * Registro de que un evento del broker ya generó la notificación para un destinatario.
 *
 * <p>RabbitMQ garantiza entrega "al menos una vez": el mismo mensaje puede llegar dos veces
 * (por ejemplo, si el servicio se cae después de enviar el mail y antes del ack). La clave
 * combina el message-id del evento con el destinatario, así una reentrega no vuelve a
 * notificar a quien ya fue notificado.</p>
 *
 * <p>Implementa {@link Persistable} porque el id lo asignamos nosotros: sin esto, Spring Data
 * no sabe si la entidad es nueva y hace un SELECT antes de cada INSERT.</p>
 */
@Getter
@Entity
@Table(name = "evento_procesado")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventoProcesado implements Persistable<String> {

  @Id
  @Column(name = "clave", length = 150)
  private String clave;

  @Column(name = "tipo_evento", nullable = false, length = 50)
  private String tipoEvento;

  @Column(name = "fecha_procesado", nullable = false)
  private LocalDateTime fechaProcesado;

  @Transient
  private boolean nuevo = true;

  public EventoProcesado(String clave, String tipoEvento) {
    this.clave = clave;
    this.tipoEvento = tipoEvento;
    this.fechaProcesado = LocalDateTime.now();
  }

  @Override
  public String getId() {
    return clave;
  }

  @Override
  public boolean isNew() {
    return nuevo;
  }

  @PostLoad
  @PostPersist
  void marcarPersistido() {
    this.nuevo = false;
  }
}
