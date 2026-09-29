package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.mensajeria;

import ar.edu.utn.frba.ddsi.notificaciones.config.ReintentosProperties;
import ar.edu.utn.frba.ddsi.notificaciones.dto.mensajes.ReintentoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.services.ProgramadorDeReintentos;
import java.time.Duration;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Programa reintentos con RabbitMQ, sin hilos dormidos ni schedulers:
 * publica el pedido en una cola sin consumidores con un TTL igual a la espera. Cuando vence,
 * Rabbit lo "dead-letterea" a la cola de reintentos, que sí tiene consumidor.
 *
 * <p>Como todas las notificaciones usan la misma espera, los mensajes vencen en orden (Rabbit
 * solo expira mensajes desde la cabeza de la cola).</p>
 */
@Component
public class ReintentosRabbitAdapter implements ProgramadorDeReintentos {

  private final RabbitTemplate rabbitTemplate;
  private final ReintentosProperties reintentos;

  public ReintentosRabbitAdapter(RabbitTemplate rabbitTemplate, ReintentosProperties reintentos) {
    this.rabbitTemplate = rabbitTemplate;
    this.reintentos = reintentos;
  }

  @Override
  public void programar(String notificacionId, Duration espera) {
    Runnable publicar = () -> rabbitTemplate.convertAndSend(
        "",                                // exchange por defecto: la routing key es el nombre de la cola
        reintentos.colaEspera(),
        new ReintentoNotificacion(notificacionId),
        mensaje -> {
          mensaje.getMessageProperties().setExpiration(String.valueOf(espera.toMillis()));
          return mensaje;
        });

    // Publicar recién cuando la notificación quedó guardada: si la transacción se revierte,
    // no queda un reintento apuntando a algo que no existe.
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
        @Override
        public void afterCommit() {
          publicar.run();
        }
      });
    } else {
      publicar.run();
    }
  }
}
