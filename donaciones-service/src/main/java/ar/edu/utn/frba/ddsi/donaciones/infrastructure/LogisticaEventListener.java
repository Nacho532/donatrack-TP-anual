package ar.edu.utn.frba.ddsi.donaciones.infrastructure;

import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.InicioRutaEvent;
import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.RutaPlanificadaEvent;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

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
            // Llama a la implementación (DonacionServiceImpl) para actualizar la base de datos relacional
            donacionService.marcarEntregada(event.donacionId(), event.patenteCamion(), fecha);
            log.info("Donación {} actualizada a ENTREGADA con éxito.", event.donacionId());
        } catch (Exception e) {
            log.error("Error al procesar el éxito de entrega para la donación {}: {}", event.donacionId(), e.getMessage());
        }
    }

    @RabbitListener(queues = "${donatrack.queues.entregas-fallidas}")
    public void handleEntregaFallida(EntregaFallidaEvent event) {
        if (event == null) return;
        log.info("Evento RabbitMQ recibido en Donaciones - EntregaFallida: donacionId={}", event.donacionId());

        try {
            // Llama a la implementación (DonacionServiceImpl) para registrar el fallo
            donacionService.marcarEntregaFallida(event.donacionId(), event.motivo());
            log.info("Donación {} actualizada a ENTREGA_FALLIDA con éxito.", event.donacionId());
        } catch (Exception e) {
            log.error("Error al procesar el fallo de entrega para la donación {}: {}", event.donacionId(), e.getMessage());
        }
    }

    /**
     * Ruta creada: sus donaciones pasan a LISTA_PARA_ENTREGAR. Una donación que no existe se saltea (reintentar no la
     * arregla). Cualquier otro error (por ejemplo, la base caída) sube: RabbitMQ reintenta y, si sigue fallando, el
     * mensaje va a la DLQ. Reprocesar es seguro: las que ya avanzaron se ignoran.
     */
    @RabbitListener(queues = "${donatrack.queues.ruta-planificada}")
    public void handleRutaPlanificada(RutaPlanificadaEvent event) {
        if (event == null || event.donacionIds() == null) return;
        log.info("Evento RabbitMQ recibido en Donaciones - RutaPlanificada: rutaId={}, donaciones={}", event.rutaId(), event.donacionIds());
        for (Long donacionId : event.donacionIds()) {
            try {
                donacionService.marcarListaParaEntregar(donacionId);
            } catch (ResourceNotFoundException e) {
                log.warn("Ruta {}: la donación {} no existe, se saltea", event.rutaId(), donacionId);
            }
        }
    }

    /** Inicio de ruta: las donaciones de la ruta pasan a EN_TRASLADO (una que falle no frena a las demás). */
    @RabbitListener(queues = "${donatrack.queues.ruta-iniciada}")
    public void handleInicioRuta(InicioRutaEvent event) {
        if (event == null || event.donacionIds() == null) return;
        log.info("Evento RabbitMQ recibido en Donaciones - InicioRuta: rutaId={}, donaciones={}", event.rutaId(), event.donacionIds());
        for (Long donacionId : event.donacionIds()) {
            try {
                donacionService.marcarEnTraslado(donacionId, event.linkSeguimiento());
            } catch (Exception e) {
                log.error("No se pudo pasar a EN_TRASLADO la donación {} de la ruta {}: {}", donacionId, event.rutaId(), e.getMessage());
            }
        }
    }
}