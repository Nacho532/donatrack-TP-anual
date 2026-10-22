package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.adapters;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Map;

@Component("springMailAdapter")
public class SpringMailAdapter implements MensajeriaCliente{
  private final JavaMailSender mailSender;
  private final TemplateEngine templateEngine;

  @Value("${spring.mail.username}")
  private String remitente;

  public SpringMailAdapter(JavaMailSender mailSender, TemplateEngine templateEngine) {
    this.mailSender = mailSender;
    this.templateEngine = templateEngine;
  }

  public void enviar(String destinatario, String asunto, String texto) {
    enviarConPlantilla(destinatario, asunto, "email/notificacion", Map.of("asunto", asunto, "texto", texto));
  }

  /**
   * Email con una plantilla propia (templates/email/...). Lo usan los correos que necesitan
   * más estructura que un texto, como el de credenciales.
   */
  public void enviarConPlantilla(String destinatario, String asunto, String plantilla, Map<String, Object> variables) {
    try {
      Context context = new Context();
      context.setVariables(variables);
      String html = templateEngine.process(plantilla, context);

      MimeMessage mensaje = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(mensaje, "UTF-8");
      helper.setFrom(remitente);
      helper.setTo(destinatario);
      helper.setSubject(asunto);
      helper.setText(html, true);
      mailSender.send(mensaje);
    } catch (MessagingException e) {
      throw new MailSendException("No se pudo construir el correo", e);
    }
  }
}
