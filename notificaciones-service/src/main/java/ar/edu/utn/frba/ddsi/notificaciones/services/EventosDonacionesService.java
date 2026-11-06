package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.DonacionAsignadaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.DonanteInactivoEvent;

/**
 * Caso de uso "notificar eventos de donaciones" (asignación de una donación, al donante y a la entidad, e
 * inactividad del donante). Es independiente de que el evento llegue por RabbitMQ.
 *
 * @see ar.edu.utn.frba.ddsi.notificaciones.infrastructure.mensajeria.DonacionesEventListener
 */
public interface EventosDonacionesService {

  void procesar(String messageId, DonacionAsignadaEvent evento);

  void procesar(String messageId, DonanteInactivoEvent evento);
}
