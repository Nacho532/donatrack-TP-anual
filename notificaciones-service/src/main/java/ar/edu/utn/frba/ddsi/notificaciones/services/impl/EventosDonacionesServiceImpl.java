package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.DonacionAsignadaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.DonanteInactivoEvent;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.EventoProcesado;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.EventoProcesadoRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.EventosDonacionesService;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.Locale;

@Service
public class EventosDonacionesServiceImpl implements EventosDonacionesService {

  private static final Logger log = LoggerFactory.getLogger(EventosDonacionesServiceImpl.class);

  private final NotificacionService notificacionService;
  private final EventoProcesadoRepository eventoProcesadoRepository;
  private final TransactionTemplate transaccion;

  public EventosDonacionesServiceImpl(NotificacionService notificacionService,
                                      EventoProcesadoRepository eventoProcesadoRepository,
                                      PlatformTransactionManager transactionManager) {
    this.notificacionService = notificacionService;
    this.eventoProcesadoRepository = eventoProcesadoRepository;
    this.transaccion = new TransactionTemplate(transactionManager);
  }

  /** Al donante (a quién fue su donación) y a la entidad (qué le llega): los mismos textos que antes por HTTP. */
  @Override
  public void procesar(String messageId, DonacionAsignadaEvent e) {
    String subcategoria = e.subcategoria() == null ? "bienes" : e.subcategoria();
    if (e.donanteId() != null) {
      notificarUnaVez(messageId, "DONACION_ASIGNADA", NotificacionRequest.para(
          TipoDestinatario.DONANTE, e.donanteId(),
          "Tu donación fue asignada",
          "Tu donación de " + subcategoria + " fue asignada a "
              + (e.entidadRazonSocial() == null ? "una entidad beneficiaria" : e.entidadRazonSocial()) + "."));
    }
    if (e.entidadId() != null) {
      notificarUnaVez(messageId, "DONACION_ASIGNADA", NotificacionRequest.para(
          TipoDestinatario.ENTIDAD_BENEFICIARIA, e.entidadId(),
          "Nueva donación asignada",
          "Se te asignó una donación de " + subcategoria + " (" + cantidad(e) + ")."));
    }
  }

  @Override
  public void procesar(String messageId, DonanteInactivoEvent e) {
    if (e.donanteId() == null) {
      log.warn("DonanteInactivo sin donante, se descarta");
      return;
    }
    notificarUnaVez(messageId, "DONANTE_INACTIVO", NotificacionRequest.para(
        TipoDestinatario.DONANTE, e.donanteId(),
        "Te extrañamos en DonaTrack",
        "Hace más de 20 días que no realizás una donación. ¡Tu aporte hace la diferencia!"));
  }

  /** "24 litros", "2,5 kilogramos". */
  private static String cantidad(DonacionAsignadaEvent e) {
    String numero = BigDecimal.valueOf(e.cantidad()).stripTrailingZeros().toPlainString().replace('.', ',');
    return e.unidad() == null ? numero : numero + " " + e.unidad().toLowerCase(Locale.ROOT);
  }

  /**
   * Igual que los eventos de incentivos: notifica y registra el evento como procesado (por mensaje y destinatario)
   * en la misma transacción, así una reentrega no avisa dos veces. Un destinatario sin contactos se loguea y no se
   * reintenta; un problema de infraestructura se propaga para que el listener reintente y después vaya a la DLQ.
   */
  private void notificarUnaVez(String messageId, String tipoEvento, NotificacionRequest request) {
    String clave = messageId == null || messageId.isBlank()
        ? null
        : messageId + "|" + request.tipoDestinatario() + "|" + request.idDestinatario();
    if (clave != null && eventoProcesadoRepository.existsById(clave)) {
      log.info("Evento {} ya notificado a {} {}: se ignora la reentrega", messageId, request.tipoDestinatario(), request.idDestinatario());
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
      log.warn("No se notificó {} a {} {}: {}", tipoEvento, request.tipoDestinatario(), request.idDestinatario(), ex.getMessage());
    }
  }
}
