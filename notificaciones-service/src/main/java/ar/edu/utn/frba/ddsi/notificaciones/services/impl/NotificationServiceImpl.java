package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.factory.NotificadorFactory;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.PoliticaReintento;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository.DestinatarioRepository;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository.NotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import java.time.Duration;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificacionService {

  private final NotificadorFactory notificadorFactory;
  private final DestinatarioRepository destinatarioRepository;
  private final NotificacionRepository notificacionRepository;

  public NotificationServiceImpl(
      NotificadorFactory notificadorFactory,
      DestinatarioRepository destinatarioRepository,
      NotificacionRepository notificacionRepository
  ) {
    this.notificadorFactory = notificadorFactory;
    this.destinatarioRepository = destinatarioRepository;
    this.notificacionRepository = notificacionRepository;
  }

  @Override
  public NotificacionResponse procesarNotificacion(NotificacionRequest request) {

    // 1. Buscar destinatario (ya tiene su medio de contacto guardado)
    Destinatario destinatario = destinatarioRepository
        .findById(request.destinatarioId())
        .orElseThrow(() -> new DatoInvalidoException(
            "No existe destinatario con id: " + request.destinatarioId()
        ));

    // 2. Construir objetos de dominio
    Mensaje mensaje = new Mensaje(request.asunto(), request.texto());
    PoliticaReintento politica = new PoliticaReintento(3, Duration.ofMinutes(5));

    Notificacion notificacion = new Notificacion(
        UUID.randomUUID().toString(),
        destinatario,
        mensaje,
        politica
    );

    // 3. Elegir notificador según el medio del destinatario
    MedioDeContacto medio = destinatario.getMedioDeContacto();
    Notificador notificador = notificadorFactory.obtenerNotificador(medio.getMedio());

    // 4. Intentar enviar
    notificacion.marcarEnProceso();

    try {
      notificador.enviar(mensaje, medio);
      notificacion.marcarEnviada();
    } catch (Exception e) {
      notificacion.registrarFallo(e.getMessage());
    }

    // 5. Persistir y retornar
    notificacionRepository.save(notificacion);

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