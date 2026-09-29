package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.dto.ContactoDto;
import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioResponse;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.DestinatarioService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DestinatarioServiceImpl implements DestinatarioService {

  private final DestinatarioRepository destinatarioRepository;

  public DestinatarioServiceImpl(DestinatarioRepository destinatarioRepository) {
    this.destinatarioRepository = destinatarioRepository;
  }

  @Override
  @Transactional
  public DestinatarioResponse reemplazarContactos(TipoDestinatario tipo, Long idExterno,
                                                  List<ContactoDto> contactos) {
    List<MedioDeContacto> nuevos = contactos.stream().map(ContactoDto::aMedioDeContacto).distinct().toList();
    List<Destinatario> existentes = destinatarioRepository.findByTipoAndIdExterno(tipo, idExterno);

    // Los que siguen, se activan; los que ya no vienen, se desactivan (no se borran: tienen historial).
    for (Destinatario existente : existentes) {
      boolean sigue = nuevos.stream().anyMatch(existente::tieneContacto);
      if (sigue) {
        existente.activar();
      } else {
        existente.desactivar();
      }
    }

    for (MedioDeContacto medio : nuevos) {
      boolean yaExiste = existentes.stream().anyMatch(d -> d.tieneContacto(medio));
      if (!yaExiste) {
        destinatarioRepository.save(new Destinatario(tipo, idExterno, medio));
      }
    }

    return aResponse(tipo, idExterno, destinatarioRepository.findByTipoAndIdExternoAndActivoTrue(tipo, idExterno));
  }

  @Override
  @Transactional(readOnly = true)
  public DestinatarioResponse obtener(TipoDestinatario tipo, Long idExterno) {
    List<Destinatario> activos = destinatarioRepository.findByTipoAndIdExternoAndActivoTrue(tipo, idExterno);
    if (activos.isEmpty()) {
      throw new RecursoNoEncontradoException("No hay contactos registrados para " + tipo + " " + idExterno + ".");
    }
    return aResponse(tipo, idExterno, activos);
  }

  private DestinatarioResponse aResponse(TipoDestinatario tipo, Long idExterno, List<Destinatario> activos) {
    return new DestinatarioResponse(tipo, idExterno,
        activos.stream().map(d -> new ContactoDto(d.getMedio(), d.getContacto())).toList());
  }
}
