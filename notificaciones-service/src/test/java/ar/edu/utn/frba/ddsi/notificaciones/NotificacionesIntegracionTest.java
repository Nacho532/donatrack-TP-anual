package ar.edu.utn.frba.ddsi.notificaciones;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.dto.ContactoDto;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.adapters.MensajeriaCliente;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.DestinatarioService;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * Prueba de punta a punta contra RabbitMQ y MySQL reales: publica eventos como lo hace
 * logistica-service y verifica lo que queda en la base.
 *
 * <p>No corre en {@code mvn verify} (el autograding no tiene broker ni base). Para correrla:</p>
 * <pre>
 *   docker compose up -d rabbitmq mysql
 *   DONATRACK_IT=true mvn -pl notificaciones-service -am verify
 * </pre>
 * Los canales (mail, SMS, WhatsApp) están mockeados: no se manda nada real.
 */
@EnabledIfEnvironmentVariable(named = "DONATRACK_IT", matches = "true")
@SpringBootTest(properties = {
    "notificaciones.reintentos.espera=PT2S",
    "spring.rabbitmq.listener.simple.retry.initial-interval=100ms"
})
class NotificacionesIntegracionTest {

  private static final String EXCHANGE = "donatrack.exchange";

  @MockitoBean(name = "springMailAdapter") MensajeriaCliente mail;
  @MockitoBean(name = "twilioSmsAdapter") MensajeriaCliente sms;
  @MockitoBean(name = "twilioWhatsappAdapter") MensajeriaCliente whatsapp;

  @Autowired RabbitTemplate rabbitTemplate;
  @Autowired AmqpAdmin amqpAdmin;
  @Autowired DestinatarioService destinatarios;
  @Autowired NotificacionRepository notificaciones;

  private long donante;
  private long entidad;

  @BeforeEach
  void setUp() {
    donante = ThreadLocalRandom.current().nextLong(1_000_000, 9_000_000);
    entidad = ThreadLocalRandom.current().nextLong(1_000_000, 9_000_000);
    destinatarios.reemplazarContactos(TipoDestinatario.DONANTE, donante,
        List.of(new ContactoDto(TipoMedioDeContacto.EMAIL, "donante" + donante + "@test.com")));
    destinatarios.reemplazarContactos(TipoDestinatario.ENTIDAD_BENEFICIARIA, entidad, List.of(
        new ContactoDto(TipoMedioDeContacto.EMAIL, "rep1." + entidad + "@test.com"),
        new ContactoDto(TipoMedioDeContacto.EMAIL, "rep2." + entidad + "@test.com")));
    amqpAdmin.purgeQueue("q.logistica.inicio-ruta.dlq", false);
  }

  private void publicar(String routingKey, Object evento, String messageId) {
    rabbitTemplate.convertAndSend(EXCHANGE, routingKey, evento, m -> {
      m.getMessageProperties().setMessageId(messageId);
      return m;
    });
  }

  private List<Notificacion> de(TipoDestinatario tipo, long id) {
    return notificaciones.buscarPorDestinatario(tipo, id);
  }

  @Test
  void entregaExitosa_notificaAlDonanteYATodosLosRepresentantesDeLaEntidad() {
    publicar("logistica.entrega.exitosa",
        new EntregaExitosaEvent(10L, entidad, donante, "AB123CD", "2026-09-28T20:30:00"), UUID.randomUUID().toString());

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      assertEquals(1, de(TipoDestinatario.DONANTE, donante).size());
      assertEquals(2, de(TipoDestinatario.ENTIDAD_BENEFICIARIA, entidad).size());
    });
    assertTrue(de(TipoDestinatario.DONANTE, donante).get(0).getMensaje().getTexto().contains("AB123CD"));
  }

  @Test
  void mismoMensajeDosVeces_seNotificaUnaSolaVez() {
    String messageId = UUID.randomUUID().toString();
    EntregaFallidaEvent evento = new EntregaFallidaEvent(11L, null, donante, "Entidad cerrada");

    publicar("logistica.entrega.fallida", evento, messageId);
    publicar("logistica.entrega.fallida", evento, messageId);

    await().atMost(Duration.ofSeconds(15))
        .untilAsserted(() -> assertEquals(1, de(TipoDestinatario.DONANTE, donante).size()));
    await().during(Duration.ofSeconds(3)).atMost(Duration.ofSeconds(5))
        .untilAsserted(() -> assertEquals(1, de(TipoDestinatario.DONANTE, donante).size()));
  }

  @Test
  void mensajeQueNoSePuedeLeer_terminaEnLaDlqYNoTrabaLaCola() {
    MessageProperties props = new MessageProperties();
    props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
    rabbitTemplate.send(EXCHANGE, "logistica.ruta.iniciada", new Message("{esto no es json".getBytes(), props));

    Message enDlq = rabbitTemplate.receive("q.logistica.inicio-ruta.dlq", 15_000);
    assertNotNull(enDlq, "el mensaje ilegible debería estar en la DLQ");

    // La cola sigue funcionando para los mensajes sanos.
    publicar("logistica.entrega.exitosa",
        new EntregaExitosaEvent(12L, null, donante, "AB123CD", "2026-09-28T20:30:00"), UUID.randomUUID().toString());
    await().atMost(Duration.ofSeconds(15))
        .untilAsserted(() -> assertEquals(1, de(TipoDestinatario.DONANTE, donante).size()));
  }

  @Test
  void envioQueFalla_seReintentaDespuesDeLaEsperaYQuedaEnviada() {
    String mailDonante = "donante" + donante + "@test.com";
    doThrow(new RuntimeException("SMTP caído")).doNothing()
        .when(mail).enviar(eq(mailDonante), anyString(), anyString());

    publicar("logistica.entrega.fallida",
        new EntregaFallidaEvent(13L, null, donante, "Dirección incorrecta"), UUID.randomUUID().toString());

    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {
      List<Notificacion> lista = de(TipoDestinatario.DONANTE, donante);
      assertEquals(1, lista.size());
      assertEquals("ENVIADA", lista.get(0).getEstado().name());
      assertEquals(2, lista.get(0).getIntentosRealizados());
    });
    verify(mail, times(2)).enviar(eq(mailDonante), anyString(), anyString());
  }
}
