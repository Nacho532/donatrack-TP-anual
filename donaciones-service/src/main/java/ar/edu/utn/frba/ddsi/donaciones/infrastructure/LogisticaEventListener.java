package ar.edu.utn.frba.ddsi.donaciones.infrastructure;

import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.InicioRutaEvent;
import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.RutaPlanificadaEvent;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * Eventos de logística que cambian el estado de las donaciones.
 *
 * <p>Dos tipos de error, dos tratamientos:</p>
 * <ul>
 *   <li>De datos (la donación no existe, la transición no es válida, la fecha viene mal): reintentar no lo arregla.
 *       Se loguea y el mensaje se descarta.</li>
 *   <li>De infraestructura (la base caída, un timeout): la excepción sube. RabbitMQ reintenta (3 intentos,
 *       {@code spring.rabbitmq.listener.simple.retry}) y, si sigue fallando, el mensaje va a la DLQ de la cola.
 *       No se pierde ningún cambio de estado. Reprocesar es seguro: cada operación ignora lo que ya se aplicó.</li>
 * </ul>
 */
@Component
public class LogisticaEventListener {

    private static final Logger log = LoggerFactory.getLogger(LogisticaEventListener.class);

    private final DonacionService donacionService;

    public LogisticaEventListener(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    @RabbitListener(queues = "${donatrack.queues.entregas-exitosas}")
    public void handleEntregaExitosa(EntregaExitosaEvent event) {
        if (event == null) return;
        log.info("Evento RabbitMQ recibido en Donaciones - EntregaExitosa: donacionId={}", event.donacionId());

        try {
            LocalDateTime fecha = LocalDateTime.parse(event.fechaYHora());
            donacionService.marcarEntregada(event.donacionId(), event.patenteCamion(), fecha);
            log.info("Donación {} actualizada a ENTREGADA con éxito.", event.donacionId());
        } catch (ResourceNotFoundException | BusinessException | DateTimeParseException e) {
            log.warn("Entrega exitosa de la donación {} descartada: {}", event.donacionId(), e.getMessage());
        }
    }

    @RabbitListener(queues = "${donatrack.queues.entregas-fallidas}")
    public void handleEntregaFallida(EntregaFallidaEvent event) {
        if (event == null) return;
        log.info("Evento RabbitMQ recibido en Donaciones - EntregaFallida: donacionId={}", event.donacionId());

        try {
            donacionService.marcarEntregaFallida(event.donacionId(), event.motivo());
            log.info("Donación {} actualizada a ENTREGA_FALLIDA con éxito.", event.donacionId());
        } catch (ResourceNotFoundException | BusinessException e) {
            log.warn("Entrega fallida de la donación {} descartada: {}", event.donacionId(), e.getMessage());
        }
    }

    /** Ruta creada: sus donaciones pasan a LISTA_PARA_ENTREGAR. Una con error de datos se saltea; las demás siguen. */
    @RabbitListener(queues = "${donatrack.queues.ruta-planificada}")
    public void handleRutaPlanificada(RutaPlanificadaEvent event) {
        if (event == null || event.donacionIds() == null) return;
        log.info("Evento RabbitMQ recibido en Donaciones - RutaPlanificada: rutaId={}, donaciones={}", event.rutaId(), event.donacionIds());
        for (Long donacionId : event.donacionIds()) {
            try {
                donacionService.marcarListaParaEntregar(donacionId);
            } catch (ResourceNotFoundException | BusinessException e) {
                log.warn("Ruta {}: la donación {} se saltea: {}", event.rutaId(), donacionId, e.getMessage());
            }
        }
    }

    /** Inicio de ruta: las donaciones de la ruta pasan a EN_TRASLADO. Una con error de datos se saltea; las demás siguen. */
    @RabbitListener(queues = "${donatrack.queues.ruta-iniciada}")
    public void handleInicioRuta(InicioRutaEvent event) {
        if (event == null || event.donacionIds() == null) return;
        log.info("Evento RabbitMQ recibido en Donaciones - InicioRuta: rutaId={}, donaciones={}", event.rutaId(), event.donacionIds());
        for (Long donacionId : event.donacionIds()) {
            try {
                donacionService.marcarEnTraslado(donacionId, event.linkSeguimiento());
            } catch (ResourceNotFoundException | BusinessException e) {
                log.warn("Ruta {}: la donación {} no pasó a EN_TRASLADO: {}", event.rutaId(), donacionId, e.getMessage());
            }
        }
    }
}