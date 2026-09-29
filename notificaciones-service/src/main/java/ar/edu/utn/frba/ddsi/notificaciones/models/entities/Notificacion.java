package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.TransicionInvalidaException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "notificacion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notificacion {

  /** UUID generado por Hibernate al persistir: así save() hace un INSERT directo (sin SELECT previo). */
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(length = 36)
  private String id;

  /** Evita que dos reintentos concurrentes de la misma notificación se pisen. */
  @Version
  private Long version;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "destinatario_id", nullable = false)
  private Destinatario destinatario;

  @Embedded
  private Mensaje mensaje;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado", nullable = false, length = 20)
  private EstadoDeNotificacion estado;

  /** Cantidad de intentos de envío realizados (el primero cuenta). */
  @Column(name = "intentos_realizados", nullable = false)
  private Integer intentosRealizados;

  @Embedded
  private PoliticaReintento politicaReintento;

  @Column(name = "fecha_creacion", nullable = false)
  private LocalDateTime fechaCreacion;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "notificacion_historial_estados",
      joinColumns = @JoinColumn(name = "notificacion_id"))
  @OrderColumn(name = "orden")
  private List<CambioDeEstado> historialEstados;

  public Notificacion(Destinatario destinatario, Mensaje mensaje, PoliticaReintento politicaReintento) {
    if (destinatario == null) {
      throw new DatoInvalidoException("El destinatario es obligatorio.");
    }
    if (mensaje == null) {
      throw new DatoInvalidoException("El mensaje es obligatorio.");
    }
    if (politicaReintento == null) {
      throw new DatoInvalidoException("La política de reintento es obligatoria.");
    }
    this.destinatario = destinatario;
    this.mensaje = mensaje;
    this.politicaReintento = politicaReintento;
    this.estado = EstadoDeNotificacion.PENDIENTE;
    this.intentosRealizados = 0;
    this.fechaCreacion = LocalDateTime.now();
    this.historialEstados = new ArrayList<>();
  }

  /** Comienza un intento de envío. Cada intento suma uno a {@code intentosRealizados}. */
  public void marcarEnProceso() {
    registrarCambioEstado(EstadoDeNotificacion.EN_PROCESO, null);
    this.intentosRealizados++;
  }

  public void marcarEnviada() {
    registrarCambioEstado(EstadoDeNotificacion.ENVIADA, null);
  }

  public void registrarFallo(String motivo) {
    registrarCambioEstado(EstadoDeNotificacion.FALLIDA, motivo);
  }

  public void marcarReintentando(String motivo) {
    registrarCambioEstado(EstadoDeNotificacion.REINTENTANDO, motivo);
  }

  /**
   * Registra que el intento en curso falló y decide qué sigue según la política.
   *
   * @return {@code true} si quedó en REINTENTANDO (hay que programar otro intento),
   *         {@code false} si se agotaron los intentos y quedó FALLIDA.
   */
  public boolean registrarFalloDeEnvio(String motivo) {
    if (deberiaReintentar()) {
      marcarReintentando(motivo);
      return true;
    }
    registrarFallo(motivo);
    return false;
  }

  public boolean deberiaReintentar() {
    return !this.estado.esEstadoFinal()
        && this.politicaReintento.permiteReintento(this.intentosRealizados);
  }

  public Duration getEsperaParaReintento() {
    return this.politicaReintento.getEsperaEntreIntentos();
  }

  private void registrarCambioEstado(EstadoDeNotificacion nuevoEstado, String motivo) {
    if (this.estado.esEstadoFinal()) {
      throw new TransicionInvalidaException(
          "No se puede cambiar el estado de una notificación en estado final: " + this.estado
      );
    }
    this.historialEstados.add(new CambioDeEstado(this.estado, nuevoEstado, motivo));
    this.estado = nuevoEstado;
  }

  public String getUltimoMotivo() {
    if (historialEstados.isEmpty()) {
      return null;
    }
    return historialEstados.get(historialEstados.size() - 1).getMotivo();
  }
}
