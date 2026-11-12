package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.CodigoVinculoEvent;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.adapters.SpringMailAdapter;
import ar.edu.utn.frba.ddsi.notificaciones.services.EnvioCodigoVinculoService;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Envía el código de verificación siempre por email, a la dirección que se está verificando. Como las credenciales,
 * no se guarda una Notificacion (el código no queda en el historial); si el envío falla, reintentos y DLQ.
 */
@Service
public class EnvioCodigoVinculoServiceImpl implements EnvioCodigoVinculoService {

  private static final String ASUNTO = "Tu código para vincular tu perfil en DonaTrack";

  private final SpringMailAdapter email;

  public EnvioCodigoVinculoServiceImpl(SpringMailAdapter email) {
    this.email = email;
  }

  @Override
  public void enviar(CodigoVinculoEvent evento) {
    email.enviarConPlantilla(evento.email(), ASUNTO, "email/codigo-vinculo", Map.of(
        "nombre", evento.nombre() == null ? "" : evento.nombre(),
        "codigo", evento.codigo(),
        "minutos", evento.minutosVigencia()));
  }
}
