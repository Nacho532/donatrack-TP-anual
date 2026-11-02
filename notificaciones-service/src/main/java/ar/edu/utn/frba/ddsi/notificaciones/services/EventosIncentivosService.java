package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.CategoriaCambiadaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.MisionCumplidaEvent;

/**
 * Caso de uso "notificar eventos de incentivos" (consigna Entrega 2: avisar al donante cuando cumplió
 * una misión y cuando cambió de categoría). Es independiente de que el evento llegue por RabbitMQ.
 *
 * @see ar.edu.utn.frba.ddsi.notificaciones.infrastructure.mensajeria.IncentivosEventListener
 */
public interface EventosIncentivosService {

  void procesar(String messageId, MisionCumplidaEvent evento);

  void procesar(String messageId, CategoriaCambiadaEvent evento);
}
