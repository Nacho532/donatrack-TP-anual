package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.InicioRutaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.EventoProcesado;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.EventoProcesadoRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.EventosLogisticaService;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class EventosLogisticaServiceImpl implements EventosLogisticaService {

  private static final Logger log = LoggerFactory.getLogger(EventosLogisticaServiceImpl.class);
  private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
  private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

  private final NotificacionService notificacionService;
  private final EventoProcesadoRepository eventoProcesadoRepository;
  private final TransactionTemplate transaccion;

  public EventosLogisticaServiceImpl(NotificacionService notificacionService,
                                     EventoProcesadoRepository eventoProcesadoRepository,
                                     PlatformTransactionManager transactionManager) {
    this.notificacionService = notificacionService;
    this.eventoProcesadoRepository = eventoProcesadoRepository;
    this.transaccion = new TransactionTemplate(transactionManager);
  }

  @Override
  public void procesar(String messageId, InicioRutaEvent e) {
    String link = e.linkSeguimiento();
    for (Long donanteId : noNulos(e.donantesIds())) {
      notificarUnaVez(messageId, "INICIO_RUTA", NotificacionRequest.para(
          TipoDestinatario.DONANTE, donanteId,
          "Tu donación está en camino",
          "El camión inició el recorrido con tu donación. Podés seguirlo en tiempo real en el mapa: " + link));
    }
    for (Long entidadId : noNulos(e.entidadesBeneficiariasIds())) {
      notificarUnaVez(messageId, "INICIO_RUTA", NotificacionRequest.para(
          TipoDestinatario.ENTIDAD_BENEFICIARIA, entidadId,
          "Una entrega está en camino",
          "El camión con una donación para tu entidad inició el recorrido. Seguilo en el mapa: " + link));
    }
  }

  @Override
  public void procesar(String messageId, EntregaExitosaEvent e) {
    String comprobante = comprobante(e);
    if (e.donanteId() != null) {
      notificarUnaVez(messageId, "ENTREGA_EXITOSA", NotificacionRequest.para(
          TipoDestinatario.DONANTE, e.donanteId(),
          "Tu donación fue entregada: ¡gracias!",
          "La entidad beneficiaria confirmó la recepción de tu donación. ¡Muchas gracias por tu aporte: ya está "
              + "ayudando a quienes más lo necesitan! " + comprobante));
    }
    if (e.entidadBeneficiariaId() != null) {
      notificarUnaVez(messageId, "ENTREGA_EXITOSA", NotificacionRequest.para(
          TipoDestinatario.ENTIDAD_BENEFICIARIA, e.entidadBeneficiariaId(),
          "Recepción de donación confirmada",
          "Registramos la recepción de la donación. " + comprobante));
    }
  }

  @Override
  public void procesar(String messageId, EntregaFallidaEvent e) {
    String motivo = e.motivo() == null || e.motivo().isBlank() ? "sin motivo informado" : e.motivo();
    if (e.donanteId() != null) {
      notificarUnaVez(messageId, "ENTREGA_FALLIDA", NotificacionRequest.para(
          TipoDestinatario.DONANTE, e.donanteId(),
          "Hubo un problema con tu entrega",
          "No se pudo concretar la entrega de tu donación N° " + e.donacionId() + ". Motivo: " + motivo + "."));
    }
    if (e.entidadBeneficiariaId() != null) {
      notificarUnaVez(messageId, "ENTREGA_FALLIDA", NotificacionRequest.para(
          TipoDestinatario.ENTIDAD_BENEFICIARIA, e.entidadBeneficiariaId(),
          "La entrega no pudo concretarse",
          "No se pudo concretar la entrega de la donación N° " + e.donacionId() + ". Motivo: " + motivo + "."));
    }
    // La consigna pide avisar también a las personas administradoras para que revisen el caso.
    notificarUnaVez(messageId, "ENTREGA_FALLIDA", NotificacionRequest.para(
        TipoDestinatario.ADMINISTRADOR, null,
        "Entrega fallida - requiere revisión",
        "La donación N° " + e.donacionId() + " no pudo entregarse. Motivo: " + motivo
            + ". Revisá si corresponde replanificarla."));
  }

  // ------------------------------------------------------------------ privados

  /**
   * Notifica a un destinatario y registra que ese evento ya se le notificó, en la misma transacción.
   * Si el mensaje del broker se reentrega, quienes ya fueron notificados se saltean.
   *
   * <p>Los problemas de datos (destinatario sin contactos) se loguean y no se reintentan: volver
   * a procesar el mensaje no los arregla. Los problemas de infraestructura (la base caída) sí se
   * propagan, para que el listener reintente y, si sigue fallando, el mensaje termine en la DLQ.</p>
   */
  private void notificarUnaVez(String messageId, String tipoEvento, NotificacionRequest request) {
    String clave = clave(messageId, request);
    if (clave != null && eventoProcesadoRepository.existsById(clave)) {
      log.info("Evento {} ya notificado a {} {}: se ignora la reentrega",
          messageId, request.tipoDestinatario(), request.idDestinatario());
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
      log.warn("No se notificó {} de {} {}: {}",
          tipoEvento, request.tipoDestinatario(), request.idDestinatario(), ex.getMessage());
    }
  }

  private static String clave(String messageId, NotificacionRequest r) {
    if (messageId == null || messageId.isBlank()) {
      return null; // productor viejo sin message-id: no podemos deduplicar
    }
    String quien = r.idDestinatario() == null ? "*" : r.idDestinatario().toString();
    return messageId + "|" + r.tipoDestinatario() + "|" + quien;
  }

  private static String comprobante(EntregaExitosaEvent e) {
    String cuando;
    try {
      LocalDateTime fecha = LocalDateTime.parse(e.fechaYHora());
      cuando = "Fecha: " + fecha.format(FECHA) + " · Hora: " + fecha.format(HORA);
    } catch (DateTimeParseException | NullPointerException ex) {
      cuando = "Fecha y hora: " + e.fechaYHora();
    }
    return "Comprobante de entrega — Donación N° " + e.donacionId() + " · " + cuando
        + " · Camión: " + e.patenteCamion() + ".";
  }

  private static List<Long> noNulos(List<Long> ids) {
    return ids == null ? List.of() : ids.stream().filter(Objects::nonNull).distinct().toList();
  }
}
