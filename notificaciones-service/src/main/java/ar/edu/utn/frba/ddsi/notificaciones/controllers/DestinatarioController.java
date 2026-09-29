package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.ContactosDestinatarioRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioResponse;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.services.DestinatarioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contactos de cada destinatario. El recurso se identifica por tipo + id externo
 * (por ejemplo /destinatarios/ENTIDAD_BENEFICIARIA/7).
 */
@RestController
@RequestMapping("/api/v1/destinatarios")
public class DestinatarioController {

  private final DestinatarioService destinatarioService;

  public DestinatarioController(DestinatarioService destinatarioService) {
    this.destinatarioService = destinatarioService;
  }

  /** Reemplaza la lista completa de contactos. Repetir el mismo PUT no cambia nada (idempotente). */
  @PutMapping("/{tipo}/{idExterno}")
  public DestinatarioResponse reemplazarContactos(@PathVariable TipoDestinatario tipo,
                                                  @PathVariable Long idExterno,
                                                  @RequestBody ContactosDestinatarioRequest request) {
    return destinatarioService.reemplazarContactos(tipo, idExterno, request.contactos());
  }

  @GetMapping("/{tipo}/{idExterno}")
  public DestinatarioResponse obtener(@PathVariable TipoDestinatario tipo, @PathVariable Long idExterno) {
    return destinatarioService.obtener(tipo, idExterno);
  }
}
