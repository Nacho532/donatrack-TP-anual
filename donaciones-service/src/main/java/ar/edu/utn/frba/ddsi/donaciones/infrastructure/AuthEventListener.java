package ar.edu.utn.frba.ddsi.donaciones.infrastructure;

import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.UsuarioCreadoEvent;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Eventos de authentication-service. Cuando crea la cuenta de un donante importado, se guarda el
 * usuarioId en el perfil. Si falla, la excepción sube: reintentos y, después, DLQ.
 */
@Component
public class AuthEventListener {

    private static final Logger log = LoggerFactory.getLogger(AuthEventListener.class);

    private final DonanteService donanteService;

    public AuthEventListener(DonanteService donanteService) {
        this.donanteService = donanteService;
    }

    @RabbitListener(queues = "${donatrack.queues.usuario-creado}")
    public void onUsuarioCreado(UsuarioCreadoEvent event) {
        log.info("Evento recibido - UsuarioCreado: donanteId={} usuarioId={}", event.donanteId(), event.usuarioId());
        donanteService.vincularCuenta(event.donanteId(), event.usuarioId());
    }
}
