package ar.edu.utn.frba.ddsi.donaciones.infrastructure;

import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.InicioRutaEvent;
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

    /*
    @RabbitListener(queues = "${donatrack.queues.ruta-iniciada}")
    public void handleInicioRuta(InicioRutaEvent event) {
        if (event == null) return;
        log.info("Evento RabbitMQ recibido en Donaciones - InicioRuta: rutaId={}", event.rutaId());

        try {
            // Asumiendo que agregás la lista de donacionIds al InicioRutaEvent en tu publisher
            donacionService.marcarEnTrasladoBatch(event.donacionIds(), event.linkSeguimiento());
            log.info("Donaciones asociadas a la ruta {} actualizadas a EN_TRASLADO con éxito.", event.rutaId());
        } catch (Exception e) {
            log.error("Error al procesar el inicio de ruta {}: {}", event.rutaId(), e.getMessage());
        }
    }
    */
}