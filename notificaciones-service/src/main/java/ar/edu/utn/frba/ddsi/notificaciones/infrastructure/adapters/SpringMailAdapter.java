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
      mailSender.send(mensaje);
    } catch (MessagingException e) {
      throw new MailSendException("No se pudo construir el correo", e);
    }
  }
}
