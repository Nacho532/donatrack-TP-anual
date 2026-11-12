package ar.edu.utn.frba.ddsi.donaciones.infrastructure;

import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.CuentaInternaCreadaEvent;
import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.CuentaInternaEliminadaEvent;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaAdministradoraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Cuentas internas de authentication-service (F24): cada cuenta ADMIN queda vinculada por usuarioId a una
 * PersonaAdministradora, que es a quien notificaciones avisa de las entregas no satisfactorias. Las de chofer se
 * ignoran: su nombre lo guarda auth y logística lo copia en la ruta.
 */
@Component
public class CuentasInternasEventListener {

    private static final Logger log = LoggerFactory.getLogger(CuentasInternasEventListener.class);
    private static final String ADMIN = "ADMIN";

    private final PersonaAdministradoraService administradoraService;

    public CuentasInternasEventListener(PersonaAdministradoraService administradoraService) {
        this.administradoraService = administradoraService;
    }

    @RabbitListener(queues = "${donatrack.queues.cuenta-interna-creada}")
    public void onCuentaInternaCreada(CuentaInternaCreadaEvent event) {
        if (ADMIN.equals(event.rol())) {
            log.info("Evento recibido - CuentaInternaCreada: usuarioId={}", event.usuarioId());
            administradoraService.vincularCuenta(event.usuarioId(), event.email(), event.nombre());
        }
    }

    @RabbitListener(queues = "${donatrack.queues.cuenta-interna-eliminada}")
    public void onCuentaInternaEliminada(CuentaInternaEliminadaEvent event) {
        if (ADMIN.equals(event.rol())) {
            log.info("Evento recibido - CuentaInternaEliminada: usuarioId={}", event.usuarioId());
            administradoraService.quitarCuenta(event.usuarioId());
        }
    }
}
