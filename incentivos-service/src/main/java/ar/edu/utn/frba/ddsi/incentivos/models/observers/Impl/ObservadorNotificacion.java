package ar.edu.utn.frba.ddsi.incentivos.models.observers.Impl;

import ar.edu.utn.frba.ddsi.incentivos.dtos.NotificacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.infrastructure.NotificacionServiceAdapter;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.observers.DatosObservador;
import ar.edu.utn.frba.ddsi.incentivos.models.observers.ObservadorInsignia;
import org.springframework.stereotype.Component;

@Component
public class ObservadorNotificacion implements ObservadorInsignia {
  private final NotificacionServiceAdapter notificacionAdapter;

  public ObservadorNotificacion(NotificacionServiceAdapter notificacionAdapter) {
    this.notificacionAdapter = notificacionAdapter;
  }

  @Override
  public void serNotificadoDe(DatosObservador datosObservador) {
    notificacionAdapter.enviarNotificacion(new NotificacionRequest(
        datosObservador.idDonante(),
        datosObservador.contacto(),
        datosObservador.medio(),
        "Enhorabuena!",
        "Felicidades, has conseguido la insignia" + datosObservador.insignia().getMision()
    ));
  }
}
