package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.config.ReintentosProperties;
import ar.edu.utn.frba.ddsi.notificaciones.dto.CambioDeEstadoResponse;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionDetalleResponse;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.canales.NotificadorFactory;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.EstadoDeNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import ar.edu.utn.frba.ddsi.notificaciones.services.ProgramadorDeReintentos;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Orquesta el caso de uso "notificar": resuelve contactos, crea la notificación, intenta el envío
 * por el canal que corresponda y, si falla, deja que el dominio decida si se reintenta.
 */
@Service
public class NotificacionServiceImpl implements NotificacionService {

  private static final Logger log = LoggerFactory.getLogger(NotificacionServiceImpl.class);

  private final NotificadorFactory notificadorFactory;
  private final DestinatarioRepository destinatarioRepository;
  private final NotificacionRepository notificacionRepository;
  private final ProgramadorDeReintentos programadorDeReintentos;
  private final ReintentosProperties reintentos;

  public NotificacionServiceImpl(NotificadorFactory notificadorFactory,
                                 DestinatarioRepository destinatarioRepository,
                                 NotificacionRepository notificacionRepository,
                                 ProgramadorDeReintentos programadorDeReintentos,
                                 ReintentosProperties reintentos) {
    this.notificadorFactory = notificadorFactory;
    this.destinatarioRepository = destinatarioRepository;
    this.notificacionRepository = notificacionRepository;
    this.programadorDeReintentos = programadorDeReintentos;
    this.reintentos = reintentos;
  }

  @Override
  @Transactional
  public List<NotificacionResponse> notificar(NotificacionRequest request) {
    List<Destinatario> contactos = resolverContactos(request);
    if (contactos.isEmpty()) {
      String quien = request.esParaTodosLosAdministradores()
          ? "ninguna persona administradora"
          : request.tipoDestinatario() + " " + request.idDestinatario();
      throw new RecursoNoEncontradoException("No hay contactos registrados para " + quien + ".");
    }

    return contactos.stream()
        .map(contacto -> {
          Notificacion notificacion = notificacionRepository.save(new Notificacion(
              contacto, new Mensaje(request.asunto(), request.texto()), reintentos.politica()));
          intentarEnvio(notificacion);
          return toResponse(notificacion);
        })
        .toList();
  }

  @Override
  @Transactional
  public void reintentar(String notificacionId) {
    Notificacion notificacion = notificacionRepository.buscarConDestinatario(notificacionId).orElse(null);
    if (notificacion == null) {
      log.warn("Reintento descartado: no existe la notificación {}", notificacionId);
      return;
    }
    if (notificacion.getEstado() != EstadoDeNotificacion.REINTENTANDO) {
      // Idempotente: un reintento duplicado o tardío no reenvía algo ya resuelto.
      log.info("Reintento ignorado: la notificación {} está {}", notificacionId, notificacion.getEstado());
      return;
    }
    if (!notificacion.getDestinatario().isActivo()) {
      notificacion.registrarFallo("El contacto fue dado de baja antes del reintento.");
      return;
    }
    intentarEnvio(notificacion);
  }

  @Override
  @Transactional(readOnly = true)
  public List<NotificacionResponse> listarPorDestinatario(TipoDestinatario tipo, Long idExterno) {
    return notificacionRepository.buscarPorDestinatario(tipo, idExterno).stream()
        .map(this::toResponse)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public NotificacionDetalleResponse obtener(String notificacionId) {
    Notificacion n = notificacionRepository.buscarConDestinatario(notificacionId)
        .orElseThrow(() -> new RecursoNoEncontradoException("No existe la notificación " + notificacionId + "."));
    Destinatario d = n.getDestinatario();
    return new NotificacionDetalleResponse(
        n.getId(), d.getTipo(), d.getIdExterno(), d.getMedio().name(), d.getContacto(),
        n.getMensaje().getAsunto(), n.getMensaje().getTexto(),
        n.getEstado().name(), n.getIntentosRealizados(), n.getFechaCreacion(),
        n.getHistorialEstados().stream()
            .map(c -> new CambioDeEstadoResponse(c.getEstadoAnterior().name(), c.getEstadoNuevo().name(),
                c.getFechaCambio(), c.getMotivo()))
            .toList());
  }

  // ------------------------------------------------------------------ privados

  private List<Destinatario> resolverContactos(NotificacionRequest request) {
    if (request.esParaTodosLosAdministradores()) {
      return destinatarioRepository.findByTipoAndActivoTrue(TipoDestinatario.ADMINISTRADOR);
    }
    return destinatarioRepository.findByTipoAndIdExternoAndActivoTrue(
        request.tipoDestinatario(), request.idDestinatario());
  }

  /** Un intento de envío. Nunca lanza por un fallo del canal: el fallo queda en el historial. */
  private void intentarEnvio(Notificacion notificacion) {
    Destinatario destinatario = notificacion.getDestinatario();
    notificacion.marcarEnProceso();
    try {
      notificadorFactory.obtenerNotificador(destinatario.getMedio())
          .enviar(notificacion.getMensaje(), destinatario.getMedioDeContacto());
      notificacion.marcarEnviada();
    } catch (Exception e) {
      String motivo = e.getClass().getSimpleName() + ": " + e.getMessage();
      boolean seReintenta = notificacion.registrarFalloDeEnvio(motivo);
      if (seReintenta) {
        log.warn("Falló el envío de la notificación {} por {} (intento {}): {}. Se reintenta en {}.",
            notificacion.getId(), destinatario.getMedio(), notificacion.getIntentosRealizados(), motivo,
            notificacion.getEsperaParaReintento());
        programadorDeReintentos.programar(notificacion.getId(), notificacion.getEsperaParaReintento());
      } else {
        log.error("La notificación {} quedó FALLIDA tras {} intentos: {}",
            notificacion.getId(), notificacion.getIntentosRealizados(), motivo);
      }
    }
  }

  @Override
  @Transactional(readOnly = true)
  public List<ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionBandejaResponse> bandeja(TipoDestinatario tipo, Long idExterno) {
    return notificacionRepository.buscarPorDestinatario(tipo, idExterno).stream()
        .map(n -> new ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionBandejaResponse(
            n.getId(),
            n.getMensaje() == null ? null : n.getMensaje().getAsunto(),
            n.getMensaje() == null ? null : n.getMensaje().getTexto(),
            n.getDestinatario().getMedio().name(),
            n.getEstado().name(),
            n.getFechaCreacion()))
        .sorted(java.util.Comparator.comparing(ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionBandejaResponse::fecha,
            java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())))
        .toList();
  }

  private NotificacionResponse toResponse(Notificacion n) {
    Destinatario d = n.getDestinatario();
    return new NotificacionResponse(
        n.getId(),
        d.getTipo(),
        d.getIdExterno(),
        d.getMedio().name(),
        n.getEstado().name(),
        n.getIntentosRealizados(),
        n.getUltimoMotivo(),
        n.getFechaCreacion()
    );
  }
}
