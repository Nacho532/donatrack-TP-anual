package ar.edu.utn.frba.ddsi.donaciones.observers.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.DonacionRegistradaEvent;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroDonacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Publica en RabbitMQ cada donación registrada para que incentivos-service actualice el progreso de
 * las misiones del donante (reemplaza al POST HTTP a incentivos).
 *
 * <p>Se publica recién cuando la transacción del registro se confirmó: si la carga falla y se deshace,
 * incentivos no se entera de una donación que no existe. Si en ese momento RabbitMQ no responde, el
 * evento se pierde y queda en el log (cubrirlo es el Transactional Outbox, bonus de la entrega 6).</p>
 */
@Component
public class IncentivosRabbitPublisher implements ObservadorRegistroDonacion {

    private static final Logger log = LoggerFactory.getLogger(IncentivosRabbitPublisher.class);

    /** Routing key del evento; incentivos ata su cola a esta misma clave. */
    public static final String ROUTING_KEY = "donaciones.donacion.registrada";

    /** Hora de Argentina: incentivos corta los meses (racha, métricas, ranking) en hora local. */
    private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public IncentivosRabbitPublisher(RabbitTemplate rabbitTemplate,
                                     @Value("${donatrack.events.exchange}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @Override
    public void donacionRegistrada(PersonaDonante donante, DonacionIndependiente donacion) {
        // Los datos se toman ahora, mientras la sesión de la transacción sigue abierta
        Subcategoria subcategoria = donacion.getSubcategoria();
        DonacionRegistradaEvent evento = new DonacionRegistradaEvent(
                donacion.getId(),
                donante.getId(),
                nombreDe(donante),
                subcategoria != null && subcategoria.getCategoria() != null ? subcategoria.getCategoria().getNombre() : null,
                subcategoria != null ? subcategoria.getNombre() : null,
                (int) Math.round(donacion.getCantidadTotal()),
                LocalDateTime.now(ZONA).toString());

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publicar(evento);
                }
            });
        } else {
            publicar(evento);
        }
    }

    private void publicar(DonacionRegistradaEvent evento) {
        try {
            rabbitTemplate.convertAndSend(exchange, ROUTING_KEY, evento);
            log.info("Donación {} publicada para incentivos", evento.donacionId());
        } catch (AmqpException e) {
            // La donación ya se guardó: no se deshace porque RabbitMQ no responda
            log.error("No se pudo publicar la donación {} para incentivos: {}", evento.donacionId(), e.getMessage());
        }
    }

    /** Persona humana: nombre y apellido; persona jurídica: razón social. */
    private static String nombreDe(PersonaDonante donante) {
        if (donante.getRazonSocial() != null && !donante.getRazonSocial().isBlank()) {
            return donante.getRazonSocial();
        }
        String nombre = donante.getNombre() == null ? "" : donante.getNombre();
        String apellido = donante.getApellido() == null ? "" : donante.getApellido();
        String completo = (nombre + " " + apellido).trim();
        return completo.isEmpty() ? null : completo;
    }
}
