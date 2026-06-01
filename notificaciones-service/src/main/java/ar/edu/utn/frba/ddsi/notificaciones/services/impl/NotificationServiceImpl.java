package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.factory.NotificadorFactory;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.PoliticaReintento;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import java.time.Duration;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificacionService {
  private final NotificadorFactory notificadorFactory;

  public NotificationServiceImpl(NotificadorFactory notificadorFactory) {
    this.notificadorFactory = notificadorFactory;
  }

  @Override
  public NotificacionResponse procesarNotificacion(NotificacionRequest request) {
    // 1. Construir objetos de dominio
    MedioDeContacto medio = new MedioDeContacto(
        request.medio(),
        request.contacto()
    );
    Destinatario destinatario = new Destinatario(
        request.destinatarioId(),
        medio
    );
    Mensaje mensaje = new Mensaje(request.asunto(), request.texto());
    PoliticaReintento politica = new PoliticaReintento(3, Duration.ofMinutes(5));

    // 2. Crear la notificación
    Notificacion notificacion = new Notificacion(
        UUID.randomUUID().toString(),
        destinatario,
        mensaje,
        politica
    );

    // 3. Elegir el notificador correcto
    Notificador notificador = notificadorFactory.obtenerNotificador(request.medio());

    // 4. Intentar enviar
    notificacion.marcarEnProceso();

    try {
      notificador.enviar(mensaje, medio);
      notificacion.marcarEnviada();
    } catch (Exception e) {
      notificacion.registrarFallo(e.getMessage());
    }

    return toResponse(notificacion);
  }

  private NotificacionResponse toResponse(Notificacion notif) {
    return new NotificacionResponse(
        notif.getId(),
        notif.getEstado().name(),
        notif.getIntentosRealizados(),
        notif.getDestinatario().getMedioDeContacto().getMedio().name(),
        notif.getUltimoMotivo(),
        notif.getFechaCreacion()
    );
  }
}
