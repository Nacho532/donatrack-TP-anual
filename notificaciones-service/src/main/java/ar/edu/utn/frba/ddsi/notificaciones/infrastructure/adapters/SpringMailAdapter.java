package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.adapters;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Component("springMailAdapter")
public class SpringMailAdapter implements MensajeriaCliente{

  private static final Logger log = LoggerFactory.getLogger(SpringMailAdapter.class);
  private final JavaMailSender mailSender;
  private final TemplateEngine templateEngine;

  @Value("${spring.mail.username}")
  private String remitente;

  public SpringMailAdapter(JavaMailSender mailSender, TemplateEngine templateEngine) {
    this.mailSender = mailSender;
    this.templateEngine = templateEngine;
  }

  public void enviar(String destinatario, String asunto, String texto) {
    try {
      Context context = new Context();
      context.setVariable("asunto", asunto);
      context.setVariable("texto", texto);
      String html = templateEngine.process("email/notificacion", context);

      MimeMessage mensaje = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(mensaje, "UTF-8");
      helper.setFrom(remitente);
      helper.setTo(destinatario);
      helper.setSubject(asunto);
      helper.setText(html, true);

      log.info("Enviando email a {} (asunto: \"{}\") por {}", destinatario, asunto, remitente);
      mailSender.send(mensaje);
      log.info("Email enviado a {}: el servidor SMTP lo aceptó", destinatario);
    } catch (MessagingException e) {
      log.error("No se pudo armar el email para {}: {}", destinatario, e.getMessage());
      throw new MailSendException("No se pudo construir el correo", e);
    } catch (MailException e) {
      // El mensaje incluye la respuesta del servidor SMTP (por ejemplo, 535 usuario o contraseña rechazados)
      log.error("El servidor SMTP rechazó el email para {}: {}", destinatario, e.getMessage());
      throw e;
    }
  }
}
