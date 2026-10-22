package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.config.CredencialesProperties;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.UsuarioCreadoEvent;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.canales.NotificadorFactory;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.services.EnvioCredencialesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Envía las credenciales siempre por email, a la dirección con la que la persona va a ingresar
 * (no al medio predeterminado).
 *
 * <ul>
 *   <li>No se crea una {@code Notificacion}: así la contraseña no queda guardada en el historial.
 *       Si el envío falla, la excepción sube y el listener reintenta (y después, DLQ).</li>
 *   <li>Límite por archivo (notificaciones.credenciales.max-por-importacion): se cuentan los donantes
 *       ya enviados de cada importación. Un reintento del mismo donante no consume otro lugar.
 *       El conteo vive en memoria: si el servicio se reinicia, vuelve a empezar.</li>
 * </ul>
 */
@Service
public class EnvioCredencialesServiceImpl implements EnvioCredencialesService {

  private static final Logger log = LoggerFactory.getLogger(EnvioCredencialesServiceImpl.class);

  private final NotificadorFactory notificadores;
  private final CredencialesProperties propiedades;
  private final Map<UUID, Set<Long>> enviadosPorImportacion = new ConcurrentHashMap<>();

  public EnvioCredencialesServiceImpl(NotificadorFactory notificadores, CredencialesProperties propiedades) {
    this.notificadores = notificadores;
    this.propiedades = propiedades;
  }

  @Override
  public void enviar(UsuarioCreadoEvent evento) {
    if (!lugarDisponible(evento)) {
      log.info("Credenciales del donante {} no enviadas: se alcanzó el límite de {} por importación",
          evento.donanteId(), propiedades.maxPorImportacion());
      return;
    }
    Mensaje mensaje = new Mensaje("Tu cuenta en DonaTrack", texto(evento));
    notificadores.obtenerNotificador(TipoMedioDeContacto.EMAIL)
        .enviar(mensaje, new MedioDeContacto(TipoMedioDeContacto.EMAIL, evento.email()));
    log.info("Credenciales enviadas al donante {}", evento.donanteId());
  }

  /** Reserva un lugar para el donante dentro del límite de su importación. */
  private boolean lugarDisponible(UsuarioCreadoEvent evento) {
    if (!propiedades.tieneLimite() || evento.importacionId() == null) {
      return true;
    }
    Set<Long> enviados = enviadosPorImportacion.computeIfAbsent(evento.importacionId(), id -> ConcurrentHashMap.newKeySet());
    synchronized (enviados) {
      if (enviados.contains(evento.donanteId())) {
        return true; // reintento del mismo donante
      }
      if (enviados.size() >= propiedades.maxPorImportacion()) {
        return false;
      }
      enviados.add(evento.donanteId());
      return true;
    }
  }

  private String texto(UsuarioCreadoEvent evento) {
    return "Te damos la bienvenida a DonaTrack. Ya tenés una cuenta para seguir tus donaciones. "
        + "Usuario: " + evento.email() + ". "
        + "Contraseña temporal: " + evento.passwordTemporal() + ". "
        + "Ingresá en " + propiedades.urlIngreso() + ".";
  }
}
