package ar.edu.utn.frba.ddsi.incentivos.infrastructure.mensajeria;

import ar.edu.utn.frba.ddsi.incentivos.eventos.DonacionRegistradaEvent;
import ar.edu.utn.frba.ddsi.incentivos.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.incentivos.services.IncentivosService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Interfaz entrante asincrónica: las donaciones (donaciones-service) y las entregas exitosas
 * (logistica-service) que impactan en el progreso de las misiones. No tiene lógica: si algo falla,
 * la excepción sube y la maneja la política del listener (reintentos y, después, DLQ).
 */
@Component
public class ActividadEventListener {

    private static final Logger log = LoggerFactory.getLogger(ActividadEventListener.class);

    private final IncentivosService incentivosService;

    public ActividadEventListener(IncentivosService incentivosService) {
        this.incentivosService = incentivosService;
    }

    @RabbitListener(queues = "${donatrack.queues.donacion-registrada}")
    public void onDonacionRegistrada(DonacionRegistradaEvent evento) {
        log.info("Evento recibido - DonacionRegistrada: donacionId={} donanteId={}", evento.donacionId(), evento.donanteId());
        incentivosService.registrarDonacion(evento);
    }

    @RabbitListener(queues = "${donatrack.queues.entrega-exitosa}")
    public void onEntregaExitosa(EntregaExitosaEvent evento) {
        log.info("Evento recibido - EntregaExitosa: donacionId={} donanteId={}", evento.donacionId(), evento.donanteId());
        incentivosService.registrarEntrega(evento);
    }
}
