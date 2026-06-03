package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioResponse;
import ar.edu.utn.frba.ddsi.notificaciones.services.DestinatarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/destinatarios")
public class DestinatarioController {

  private final DestinatarioService destinatarioService;

  public DestinatarioController(DestinatarioService destinatarioService) {
    this.destinatarioService = destinatarioService;
  }

  @PostMapping
  public ResponseEntity<DestinatarioResponse> registrar(@RequestBody DestinatarioRequest request) {
    DestinatarioResponse response = destinatarioService.registrar(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }
}