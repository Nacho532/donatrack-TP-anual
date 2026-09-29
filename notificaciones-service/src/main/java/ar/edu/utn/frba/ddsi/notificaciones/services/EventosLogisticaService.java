package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.InicioRutaEvent;

/**
 * Caso de uso "notificar eventos de logística" (consigna Entrega 3, Eventos - Parte II).
 * Decide a quién notificar y con qué texto; es independiente de que el evento llegue por RabbitMQ.
 *
 * @see ar.edu.utn.frba.ddsi.notificaciones.infrastructure.mensajeria.LogisticaEventListener
 */
public interface EventosLogisticaService {

  void procesar(String messageId, InicioRutaEvent evento);

  void procesar(String messageId, EntregaExitosaEvent evento);

  void procesar(String messageId, EntregaFallidaEvent evento);
}
