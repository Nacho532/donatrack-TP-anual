package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.MedioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;

public class NotificadorEmail implements Notificador {

  @Override
  public void enviar(Mensaje mensaje, MedioDeContacto contacto) {
    System.out.println("═══════════════════════════════════════════");
    System.out.println("  [EMAIL - SIMULADO]");
    System.out.println("  Para: " + contacto.getContacto());
    System.out.println("  Asunto: " + mensaje.getAsunto());
    System.out.println("  Cuerpo: " + mensaje.getTexto());
    System.out.println("  Estado: ENVIADO (simulado)");
    System.out.println("═══════════════════════════════════════════");
  }

}
