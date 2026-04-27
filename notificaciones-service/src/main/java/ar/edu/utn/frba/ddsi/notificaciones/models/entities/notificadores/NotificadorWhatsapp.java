package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores;

import ar.edu.utn.frba.ddsi.common.domain.Contactable;
import ar.edu.utn.frba.ddsi.common.domain.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.domain.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.medioDeContactoNoEncontradoException.MedioDeContactoNoEncontradoException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;

public class NotificadorWhatsapp implements Notificador {

  @Override
  public void enviar(Mensaje mensaje, Contactable destinatario) {
    MedioDeContacto medio = destinatario
        .obtenerMedioPorTipo(TipoMedioDeContacto.WHATSAPP)
        .orElseThrow(() -> new MedioDeContactoNoEncontradoException(
            "El destinatario no tiene un medio de contacto de tipo WHATSAPP configurado."
        ));

    System.out.println("═══════════════════════════════════════════");
    System.out.println("  [WHATSAPP - SIMULADO]");
    System.out.println("  Para: " + medio.getContacto());
    System.out.println("  Mensaje: " + mensaje.getTexto());
    System.out.println("  Estado: ENVIADO (simulado)");
    System.out.println("═══════════════════════════════════════════");
  }
}

