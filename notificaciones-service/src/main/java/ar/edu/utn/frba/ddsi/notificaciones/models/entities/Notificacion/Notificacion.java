package ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;

import ar.edu.utn.frba.ddsi.notificaciones.exceptions.datoInvalidoException.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.transicionInvalida.TransicionInvalidaException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.CambioDeEstado.CambioDeEstado;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.PoliticaDeReintento.PoliticaReintento;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.EstadoDeNotificacion;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

@Getter
public class Notificacion {
  private String id;
  private Destinatario destinatario;
  private Mensaje mensaje;
  private EstadoDeNotificacion estado;
  private Integer intentosRealizados;
  private PoliticaReintento politicaReintento;
  private LocalDateTime fechaCreacion;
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

  private void registrarCambioEstado(EstadoDeNotificacion nuevoEstado, String
          motivo) {
    if (this.estado.esEstadoFinal()) {
      throw new TransicionInvalidaException(
              "No se puede cambiar el estado de una notificación en estado final: " + this.estado
      );
    }
    this.historialEstados.add(new CambioDeEstado(this.estado, nuevoEstado, motivo));
    this.estado = nuevoEstado;
  }
}
