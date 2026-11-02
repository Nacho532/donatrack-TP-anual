package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.CategoriaCambiadaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.MisionCumplidaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.EventoProcesado;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.EventoProcesadoRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.EventosIncentivosService;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class EventosIncentivosServiceImpl implements EventosIncentivosService {

  private static final Logger log = LoggerFactory.getLogger(EventosIncentivosServiceImpl.class);

  private final NotificacionService notificacionService;
  private final EventoProcesadoRepository eventoProcesadoRepository;
  private final TransactionTemplate transaccion;

  public EventosIncentivosServiceImpl(NotificacionService notificacionService,
                                      EventoProcesadoRepository eventoProcesadoRepository,
                                      PlatformTransactionManager transactionManager) {
    this.notificacionService = notificacionService;
    this.eventoProcesadoRepository = eventoProcesadoRepository;
    this.transaccion = new TransactionTemplate(transactionManager);
  }

  @Override
  public void procesar(String messageId, MisionCumplidaEvent e) {
    if (e.donanteId() == null) {
      log.warn("MisionCumplida sin donante, se descarta");
      return;
    }
    notificarUnaVez(messageId, "MISION_CUMPLIDA", NotificacionRequest.para(
        TipoDestinatario.DONANTE, e.donanteId(),
        "¡Cumpliste una misión!",
        "¡Felicitaciones! Cumpliste la misión «" + e.mision() + "» y ganaste su insignia. "
            + "Podés verla en la sección Incentivos y elegir si se muestra en tu perfil."));
  }

  @Override
  public void procesar(String messageId, CategoriaCambiadaEvent e) {
    if (e.donanteId() == null) {
      log.warn("CategoriaCambiada sin donante, se descarta");
      return;
    }
    notificarUnaVez(messageId, "CATEGORIA_CAMBIADA", NotificacionRequest.para(
        TipoDestinatario.DONANTE, e.donanteId(),
        "Subiste de categoría",
        "¡Felicitaciones! Pasaste de " + e.categoriaAnterior() + " a " + e.categoriaNueva()
            + ". Ya tenés nuevas misiones disponibles en la sección Incentivos."));
  }

  /**
   * Notifica y registra el evento como procesado en la misma transacción (igual que los eventos de
   * logística): si el broker reentrega el mensaje, no se avisa dos veces. Un donante sin contactos se
   * loguea y no se reintenta; un problema de infraestructura sí se propaga para que el listener
   * reintente y, si sigue fallando, el mensaje vaya a la DLQ.
   */
  private void notificarUnaVez(String messageId, String tipoEvento, NotificacionRequest request) {
    String clave = messageId == null || messageId.isBlank()
        ? null
        : messageId + "|" + request.tipoDestinatario() + "|" + request.idDestinatario();
    if (clave != null && eventoProcesadoRepository.existsById(clave)) {
      log.info("Evento {} ya notificado al donante {}: se ignora la reentrega", messageId, request.idDestinatario());
      return;
    }
    try {
      transaccion.executeWithoutResult(status -> {
        notificacionService.notificar(request);
        if (clave != null) {
          eventoProcesadoRepository.save(new EventoProcesado(clave, tipoEvento));
        }
      });
    } catch (RecursoNoEncontradoException | DatoInvalidoException ex) {
      log.warn("No se notificó {} al donante {}: {}", tipoEvento, request.idDestinatario(), ex.getMessage());
    }
  }
}
