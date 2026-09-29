package ar.edu.utn.frba.ddsi.notificaciones.services;

import java.time.Duration;

/**
 * Puerto de salida: agenda un nuevo intento de envío para dentro de {@code espera}.
 * La implementación usa RabbitMQ (cola con TTL); el servicio no conoce ese detalle.
 */
public interface ProgramadorDeReintentos {
  void programar(String notificacionId, Duration espera);
}
