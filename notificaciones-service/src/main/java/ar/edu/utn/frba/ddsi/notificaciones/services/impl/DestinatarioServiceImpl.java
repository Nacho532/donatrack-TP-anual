package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioResponse;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository.DestinatarioRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.DestinatarioService;
import org.springframework.stereotype.Service;

@Service
public class DestinatarioServiceImpl implements DestinatarioService {

  private final DestinatarioRepository destinatarioRepository;

  public DestinatarioServiceImpl(DestinatarioRepository destinatarioRepository) {
    this.destinatarioRepository = destinatarioRepository;
  }

  @Override
  public DestinatarioResponse registrar(DestinatarioRequest request) {
    MedioDeContacto medio = new MedioDeContacto(request.medio(), request.contacto());
    Destinatario destinatario = new Destinatario(request.id(), medio);
    destinatarioRepository.save(destinatario);

    return new DestinatarioResponse(
        destinatario.getId(),
        destinatario.getMedioDeContacto().getMedio(),
        destinatario.getMedioDeContacto().getContacto()
    );
  }
}