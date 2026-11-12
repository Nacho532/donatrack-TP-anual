package ar.edu.utn.frba.ddsi.notificaciones.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topología RabbitMQ de notificaciones-service.
 *
 * <pre>
 *  logistica ──► donatrack.exchange (topic)
 *                   ├─ logistica.ruta.iniciada   ─► q.logistica.inicio-ruta ──┐
 *                   ├─ logistica.entrega.exitosa ─► q.logistica.entrega-exitosa ├─► LogisticaEventListener
 *                   └─ logistica.entrega.fallida ─► q.logistica.entrega-fallida ┘
 *
 *  incentivos ─► donatrack.exchange
 *                   ├─ incentivos.mision.cumplida    ─► q.incentivos.mision-cumplida    ─┐
 *                   └─ incentivos.categoria.cambiada ─► q.incentivos.categoria-cambiada ─┴─► IncentivosEventListener
 *
 *  donaciones ─► donatrack.exchange
 *                   ├─ donaciones.donacion.asignada ─► q.donaciones.donacion-asignada ─┐
 *                   └─ donaciones.donante.inactivo  ─► q.donaciones.donante-inactivo  ─┴─► DonacionesEventListener
 *
 *  Si un mensaje falla después de los reintentos del listener (o no se puede leer),
 *  se rechaza sin requeue y Rabbit lo mueve por donatrack.dlx a &lt;cola&gt;.dlq.
 *
 *  Reintentos de envío (mail/SMS caído):
 *    NotificacionService ─► q.notificaciones.reintentos.espera  (sin consumidor, TTL = espera)
 *                              └─ al vencer el TTL ─► q.notificaciones.reintentos ─► ReintentoListener
 * </pre>
 *
 * <p>Ojo al migrar desde la versión anterior: Rabbit no permite cambiar los argumentos de una
 * cola existente (PRECONDITION_FAILED). Hay que borrar las colas q.logistica.* antes de levantar
 * esta versión.</p>
 */
@Configuration
public class RabbitMqConfig {

  @Value("${donatrack.events.exchange}")
  private String exchangeName;

  @Value("${donatrack.events.dead-letter-exchange}")
  private String dlxName;

  @Value("${donatrack.events.queues.inicio-ruta}")
  private String queueInicioRuta;

  @Value("${donatrack.events.queues.entrega-exitosa}")
  private String queueEntregaExitosa;

  @Value("${donatrack.events.queues.entrega-fallida}")
  private String queueEntregaFallida;

  @Value("${donatrack.events.queues.contactos-actualizados}")
  private String queueContactosActualizados;

  @Value("${donatrack.events.queues.usuario-creado}")
  private String queueUsuarioCreado;

  @Value("${donatrack.events.queues.codigo-vinculo}")
  private String queueCodigoVinculo;

  @Value("${donatrack.events.queues.mision-cumplida}")
  private String queueMisionCumplida;

  @Value("${donatrack.events.queues.categoria-cambiada}")
  private String queueCategoriaCambiada;

  @Value("${donatrack.events.queues.donacion-asignada}")
  private String queueDonacionAsignada;

  @Value("${donatrack.events.queues.donante-inactivo}")
  private String queueDonanteInactivo;

  @Value("${notificaciones.reintentos.cola}")
  private String queueReintentos;

  @Value("${notificaciones.reintentos.cola-espera}")
  private String queueEspera;

  // ------------------------------------------------------------------ exchanges

  @Bean
  public TopicExchange donatrackExchange() {
    return new TopicExchange(exchangeName, true, false);
  }

  @Bean
  public DirectExchange deadLetterExchange() {
    return new DirectExchange(dlxName, true, false);
  }

  // ------------------------------------------------------------------ eventos de logística

  @Bean
  public Queue queueInicioRuta() {
    return colaConDlq(queueInicioRuta);
  }

  @Bean
  public Queue queueEntregaExitosa() {
    return colaConDlq(queueEntregaExitosa);
  }

  @Bean
  public Queue queueEntregaFallida() {
    return colaConDlq(queueEntregaFallida);
  }

  @Bean
  public Binding bindingInicioRuta() {
    return BindingBuilder.bind(queueInicioRuta()).to(donatrackExchange()).with("logistica.ruta.iniciada");
  }

  @Bean
  public Binding bindingEntregaExitosa() {
    return BindingBuilder.bind(queueEntregaExitosa()).to(donatrackExchange()).with("logistica.entrega.exitosa");
  }

  @Bean
  public Binding bindingEntregaFallida() {
    return BindingBuilder.bind(queueEntregaFallida()).to(donatrackExchange()).with("logistica.entrega.fallida");
  }

  // ------------------------------------------------------------------ eventos de donaciones

  /** Contactos de cada destinatario: reemplaza al PUT /destinatarios que hacía donaciones por HTTP. */
  @Bean
  public Queue queueContactosActualizados() {
    return colaConDlq(queueContactosActualizados);
  }

  @Bean
  public Binding bindingContactosActualizados() {
    return BindingBuilder.bind(queueContactosActualizados()).to(donatrackExchange())
        .with("donaciones.contactos.actualizados");
  }

  // ------------------------------------------------------------------ eventos de autenticación

  /** Cuentas creadas para donantes importados: se les envían las credenciales. */
  @Bean
  public Queue queueUsuarioCreado() {
    return colaConDlq(queueUsuarioCreado);
  }

  @Bean
  public Binding bindingUsuarioCreado() {
    return BindingBuilder.bind(queueUsuarioCreado()).to(donatrackExchange()).with("auth.usuario.creado");
  }

  /** Códigos para vincular una cuenta nueva con un perfil existente (F21). */
  @Bean
  public Queue queueCodigoVinculo() {
    return colaConDlq(queueCodigoVinculo);
  }

  @Bean
  public Binding bindingCodigoVinculo() {
    return BindingBuilder.bind(queueCodigoVinculo()).to(donatrackExchange()).with("donaciones.vinculo.codigo");
  }

  @Bean
  public Queue dlqCodigoVinculo() {
    return dlq(queueCodigoVinculo);
  }

  @Bean
  public Binding bindingDlqCodigoVinculo() {
    return BindingBuilder.bind(dlqCodigoVinculo()).to(deadLetterExchange()).with(queueCodigoVinculo);
  }

  /** Cuentas ADMIN y CHOFER creadas en P35: mismas credenciales por email, a la misma cola (el evento trae el rol). */
  @Bean
  public Binding bindingCuentaInternaCreada() {
    return BindingBuilder.bind(queueUsuarioCreado()).to(donatrackExchange()).with("auth.cuenta-interna.creada");
  }

  @Bean
  public Queue dlqUsuarioCreado() {
    return dlq(queueUsuarioCreado);
  }

  @Bean
  public Binding bindingDlqUsuarioCreado() {
    return BindingBuilder.bind(dlqUsuarioCreado()).to(deadLetterExchange()).with(queueUsuarioCreado);
  }

  // ------------------------------------------------------------------ eventos de incentivos

  /** Misión cumplida y cambio de categoría: se le avisa al donante. */
  @Bean
  public Queue queueMisionCumplida() {
    return colaConDlq(queueMisionCumplida);
  }

  @Bean
  public Queue queueCategoriaCambiada() {
    return colaConDlq(queueCategoriaCambiada);
  }

  @Bean
  public Binding bindingMisionCumplida() {
    return BindingBuilder.bind(queueMisionCumplida()).to(donatrackExchange()).with("incentivos.mision.cumplida");
  }

  @Bean
  public Binding bindingCategoriaCambiada() {
    return BindingBuilder.bind(queueCategoriaCambiada()).to(donatrackExchange()).with("incentivos.categoria.cambiada");
  }

  @Bean
  public Queue dlqMisionCumplida() {
    return dlq(queueMisionCumplida);
  }

  @Bean
  public Queue dlqCategoriaCambiada() {
    return dlq(queueCategoriaCambiada);
  }

  @Bean
  public Binding bindingDlqMisionCumplida() {
    return BindingBuilder.bind(dlqMisionCumplida()).to(deadLetterExchange()).with(queueMisionCumplida);
  }

  @Bean
  public Binding bindingDlqCategoriaCambiada() {
    return BindingBuilder.bind(dlqCategoriaCambiada()).to(deadLetterExchange()).with(queueCategoriaCambiada);
  }

  // ------------------------------------------------------------------ eventos de donaciones

  @Bean
  public Queue queueDonacionAsignada() {
    return colaConDlq(queueDonacionAsignada);
  }

  @Bean
  public Queue queueDonanteInactivo() {
    return colaConDlq(queueDonanteInactivo);
  }

  @Bean
  public Binding bindingDonacionAsignada() {
    return BindingBuilder.bind(queueDonacionAsignada()).to(donatrackExchange()).with("donaciones.donacion.asignada");
  }

  @Bean
  public Binding bindingDonanteInactivo() {
    return BindingBuilder.bind(queueDonanteInactivo()).to(donatrackExchange()).with("donaciones.donante.inactivo");
  }

  @Bean
  public Queue dlqDonacionAsignada() {
    return dlq(queueDonacionAsignada);
  }

  @Bean
  public Queue dlqDonanteInactivo() {
    return dlq(queueDonanteInactivo);
  }

  @Bean
  public Binding bindingDlqDonacionAsignada() {
    return BindingBuilder.bind(dlqDonacionAsignada()).to(deadLetterExchange()).with(queueDonacionAsignada);
  }

  @Bean
  public Binding bindingDlqDonanteInactivo() {
    return BindingBuilder.bind(dlqDonanteInactivo()).to(deadLetterExchange()).with(queueDonanteInactivo);
  }

  // ------------------------------------------------------------------ reintentos de envío

  /** Cola "sala de espera": nadie la consume. Cuando vence el TTL del mensaje, Rabbit lo reenvía a la cola de reintentos. */
  @Bean
  public Queue queueEsperaReintentos() {
    return QueueBuilder.durable(queueEspera)
        .deadLetterExchange("")               // exchange por defecto: rutea por nombre de cola
        .deadLetterRoutingKey(queueReintentos)
        .build();
  }

  @Bean
  public Queue queueReintentos() {
    return colaConDlq(queueReintentos);
  }

  // ------------------------------------------------------------------ DLQs

  @Bean
  public Queue dlqInicioRuta() {
    return dlq(queueInicioRuta);
  }

  @Bean
  public Queue dlqEntregaExitosa() {
    return dlq(queueEntregaExitosa);
  }

  @Bean
  public Queue dlqEntregaFallida() {
    return dlq(queueEntregaFallida);
  }

  @Bean
  public Queue dlqContactosActualizados() {
    return dlq(queueContactosActualizados);
  }

  @Bean
  public Queue dlqReintentos() {
    return dlq(queueReintentos);
  }

  @Bean
  public Binding bindingDlqInicioRuta() {
    return BindingBuilder.bind(dlqInicioRuta()).to(deadLetterExchange()).with(queueInicioRuta);
  }

  @Bean
  public Binding bindingDlqEntregaExitosa() {
    return BindingBuilder.bind(dlqEntregaExitosa()).to(deadLetterExchange()).with(queueEntregaExitosa);
  }

  @Bean
  public Binding bindingDlqEntregaFallida() {
    return BindingBuilder.bind(dlqEntregaFallida()).to(deadLetterExchange()).with(queueEntregaFallida);
  }

  @Bean
  public Binding bindingDlqContactosActualizados() {
    return BindingBuilder.bind(dlqContactosActualizados()).to(deadLetterExchange()).with(queueContactosActualizados);
  }

  @Bean
  public Binding bindingDlqReintentos() {
    return BindingBuilder.bind(dlqReintentos()).to(deadLetterExchange()).with(queueReintentos);
  }

  // ------------------------------------------------------------------ conversión

  /**
   * JSON con Jackson 3. El Jackson2JsonMessageConverter anterior está deprecado "for removal"
   * en Spring AMQP 4. El tipo de destino se infiere del parámetro del @RabbitListener, así que
   * no hace falta compartir clases con logistica.
   */
  @Bean
  public MessageConverter jsonMessageConverter() {
    return new JacksonJsonMessageConverter();
  }

  // ------------------------------------------------------------------ helpers

  private Queue colaConDlq(String nombre) {
    return QueueBuilder.durable(nombre)
        .deadLetterExchange(dlxName)
        .deadLetterRoutingKey(nombre)   // cada cola rebota a su propia DLQ
        .build();
  }

  private Queue dlq(String nombreCola) {
    return QueueBuilder.durable(nombreCola + ".dlq").build();
  }
}
