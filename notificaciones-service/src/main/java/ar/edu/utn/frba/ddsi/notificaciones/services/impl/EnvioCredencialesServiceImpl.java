package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.config.CredencialesProperties;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.UsuarioCreadoEvent;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.adapters.SpringMailAdapter;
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

  private static final String ASUNTO = "Tu cuenta en DonaTrack está lista";

  private final SpringMailAdapter email;
  private final CredencialesProperties propiedades;
  private final Map<UUID, Set<Long>> enviadosPorImportacion = new ConcurrentHashMap<>();

  public EnvioCredencialesServiceImpl(SpringMailAdapter email, CredencialesProperties propiedades) {
    this.email = email;
    this.propiedades = propiedades;
  }

  @Override
  public void enviar(UsuarioCreadoEvent evento) {
    if (!lugarDisponible(evento)) {
      log.info("Credenciales del donante {} no enviadas: se alcanzó el límite de {} por importación",
          evento.donanteId(), propiedades.maxPorImportacion());
      return;
    }
    email.enviarConPlantilla(evento.email(), ASUNTO, "email/credenciales", Map.of(
        "email", evento.email(),
        "password", evento.passwordTemporal(),
        "urlIngreso", propiedades.urlIngreso(),
        "interna", evento.esCuentaInterna()));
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
}
