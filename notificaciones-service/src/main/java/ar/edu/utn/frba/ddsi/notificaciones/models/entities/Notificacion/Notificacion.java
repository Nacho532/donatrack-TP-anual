package ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;

import ar.edu.utn.frba.ddsi.common.domain.MedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.CambioDeEstado.CambioDeEstado;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.PoliticaDeReintento.PoliticaReintento;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.EstadoDeNotificacion;
import java.time.LocalDateTime;
import java.util.ArrayList;
import lombok.Getter;

@Getter
public class Notificacion {
  private String id;
  private String destinatarioId;
  private MedioDeContacto contacto;
  private Mensaje mensaje;
  private EstadoDeNotificacion estado;
  private int intentosRealizados;
  private PoliticaReintento politicaReintento;
  private LocalDateTime fechaCreacion;
  private ArrayList<CambioDeEstado> historialEstados;

  public void registrarCambioEstado(EstadoDeNotificacion nuevoEstado, String motivo) {
    CambioDeEstado cambio = new CambioDeEstado(this.estado, nuevoEstado, motivo);
    this.historialEstados.add(cambio);
    this.estado = nuevoEstado;
  }

}
