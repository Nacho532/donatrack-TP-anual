package ar.edu.utn.frba.ddsi.donaciones.observers.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.DonacionAsignadaEvent;
import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.DonanteInactivoEvent;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorDonaciones;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

/**
 * Avisos de donaciones a notificaciones-service por RabbitMQ (asignación e inactividad). Reemplaza al
 * NotificacionHttpObserver: el TP pide que la integración con notificaciones sea asincrónica, por una cola de
 * mensajes. Además, por HTTP la asignación esperaba a que notificaciones mandara los mails (varios segundos por
 * contacto); ahora el pedido termina enseguida y el envío ocurre aparte.
 *
 * <p>Se publica recién cuando la transacción se confirmó (si la asignación se deshace, no se avisa nada) y cada
 * mensaje lleva un message-id: notificaciones lo usa para no avisar dos veces si el broker lo reentrega.</p>
 *
 * <p>Los avisos de logística (ruta iniciada, entrega exitosa y fallida) no salen de acá: notificaciones los
 * envía al consumir los eventos que publica logística.</p>
 */
@Component
@Order(2)
public class NotificacionesRabbitPublisher implements ObservadorDonaciones {

    private static final Logger log = LoggerFactory.getLogger(NotificacionesRabbitPublisher.class);

    /** Routing keys; notificaciones ata sus colas a estas mismas claves. */
    public static final String DONACION_ASIGNADA = "donaciones.donacion.asignada";
    public static final String DONANTE_INACTIVO = "donaciones.donante.inactivo";

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public NotificacionesRabbitPublisher(RabbitTemplate rabbitTemplate,
                                         @Value("${donatrack.events.exchange}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @Override
    public void donacionAsignada(DonacionIndependiente donacion, Necesidad necesidadAsignada) {
        // Los datos se toman ahora, mientras la sesión de la transacción sigue abierta
        EntidadBeneficiaria entidad = necesidadAsignada.getEntidad();
        DonacionAsignadaEvent evento = new DonacionAsignadaEvent(
                donacion.getId(),
                donacion.getDonante() == null ? null : donacion.getDonante().getId(),
                entidad == null ? null : entidad.getId(),
                entidad == null ? null : entidad.getRazonSocial(),
                donacion.getSubcategoria() == null ? null : donacion.getSubcategoria().getNombre(),
                donacion.getCantidadTotal(),
                donacion.getUnidad() == null ? null : donacion.getUnidad().name());
        alConfirmar(DONACION_ASIGNADA, evento, "asignación de la donación " + donacion.getId());
    }

    @Override
    public void donanteInactivo(PersonaDonante donante) {
        alConfirmar(DONANTE_INACTIVO, new DonanteInactivoEvent(donante.getId()), "inactividad del donante " + donante.getId());
    }

    @Override
    public void rutaIniciada(DonacionIndependiente donacion, String linkSeguimiento) {
        // Lo avisa notificaciones con el evento de logística
    }

    @Override
    public void entregaExitosa(DonacionIndependiente donacion, String camionPatente, String fechaHoraEvento) {
        // Lo avisa notificaciones con el evento de logística
    }

    @Override
    public void entregaFallida(DonacionIndependiente donacion, String motivo) {
        // Lo avisa notificaciones con el evento de logística
    }

    /** Publica después del commit (o ya, si no hay transacción, como en el aviso de inactividad). */
    private void alConfirmar(String routingKey, Object evento, String descripcion) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publicar(routingKey, evento, descripcion);
                }
            });
        } else {
            publicar(routingKey, evento, descripcion);
        }
    }

    private void publicar(String routingKey, Object evento, String descripcion) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, evento, mensaje -> {
                mensaje.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                return mensaje;
            });
            log.info("Publicado para notificaciones: {}", descripcion);
        } catch (AmqpException e) {
            // Lo que se avisa ya está guardado: no se deshace porque RabbitMQ no responda
            log.error("No se pudo publicar para notificaciones ({}): {}", descripcion, e.getMessage());
        }
    }
}
