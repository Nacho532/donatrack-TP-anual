package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores;

import ar.edu.utn.frba.ddsi.common.domain.Contactable;
import ar.edu.utn.frba.ddsi.common.domain.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.domain.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.medioDeContactoNoEncontradoException.MedioDeContactoNoEncontradoException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;
import java.util.ArrayList;

public class NotificadorEmail implements Notificador {

  @Override
  public void enviar(Mensaje mensaje, Contactable destinatario) {
    MedioDeContacto medio = destinatario
        .obtenerMedioPorTipo(TipoMedioDeContacto.EMAIL)
        .orElseThrow(() -> new MedioDeContactoNoEncontradoException(
            "El destinatario no tiene un medio de contacto de tipo EMAIL configurado."
        ));

    System.out.println("═══════════════════════════════════════════");
    System.out.println("  [EMAIL - SIMULADO]");
    System.out.println("  Para: " + medio.getContacto());
    System.out.println("  Asunto: " + mensaje.getAsunto());
    System.out.println("  Cuerpo: " + mensaje.getTexto());
    System.out.println("  Estado: ENVIADO (simulado)");
    System.out.println("═══════════════════════════════════════════");
  }

}
