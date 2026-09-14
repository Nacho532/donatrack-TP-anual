package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.TransicionInvalidaException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.EstadoDeNotificacion;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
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

  @Id
  private String id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "destinatario_id", nullable = false)
  private Destinatario destinatario;

  @Embedded
  private Mensaje mensaje;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado", nullable = false)
  private EstadoDeNotificacion estado;

  @Column(name = "intentos_realizados")
  private Integer intentosRealizados;

  @Embedded
  private PoliticaReintento politicaReintento;

  @Column(name = "fecha_creacion")
  private LocalDateTime fechaCreacion;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "notificacion_historial_estados",
      joinColumns = @JoinColumn(name = "notificacion_id"))
  @OrderColumn(name = "orden")
  private List<CambioDeEstado> historialEstados;

  public Notificacion(String id,
                      Destinatario destinatario,
                      Mensaje mensaje,
                      PoliticaReintento politicaReintento) {
    if (destinatario == null) {
      throw new DatoInvalidoException("El destinatario es obligatorio.");
    }
    if (mensaje == null) {
      throw new DatoInvalidoException("El mensaje es obligatorio.");
    }
    if (politicaReintento == null) {
      throw new DatoInvalidoException("La política de reintento es obligatoria.");
    }

    this.id = id;
    this.destinatario = destinatario;
    this.mensaje = mensaje;
    this.politicaReintento = politicaReintento;
    this.estado = EstadoDeNotificacion.PENDIENTE;
    this.intentosRealizados = 0;
    this.fechaCreacion = LocalDateTime.now();
    this.historialEstados = new ArrayList<>();
  }

  public void marcarEnProceso() {
    registrarCambioEstado(EstadoDeNotificacion.EN_PROCESO, null);
  }

  public void marcarEnviada() {
    registrarCambioEstado(EstadoDeNotificacion.ENVIADA, null);
  }

  public void registrarFallo(String motivo) {
    registrarCambioEstado(EstadoDeNotificacion.FALLIDA, motivo);
  }

  public void marcarReintentando(String motivo) {
    registrarCambioEstado(EstadoDeNotificacion.REINTENTANDO, motivo);
    this.intentosRealizados++;
  }

  public boolean deberiaReintentar() {
    return this.estado != EstadoDeNotificacion.ENVIADA
        && this.estado != EstadoDeNotificacion.FALLIDA
        && this.politicaReintento.permiteReintento(this.intentosRealizados);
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