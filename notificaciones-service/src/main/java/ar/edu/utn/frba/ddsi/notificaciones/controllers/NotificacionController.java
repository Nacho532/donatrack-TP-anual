package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notificaciones")
public class NotificacionController {

  private final NotificacionService notificacionService;

  public NotificacionController(NotificacionService notificacionService) {
    this.notificacionService = notificacionService;
  }

  @PostMapping
  public ResponseEntity<NotificacionResponse> enviarNotificacion(
      @RequestBody NotificacionRequest request
  ) {
    NotificacionResponse response = notificacionService.procesarNotificacion(request);

    // La notificación se registra siempre; el status refleja el resultado del envío.
    HttpStatus status = "FALLIDA".equals(response.estado())
        ? HttpStatus.BAD_GATEWAY      // el proveedor externo rechazó
        : HttpStatus.CREATED;         // envío exitoso, recurso creado

    return ResponseEntity.status(status).body(response);
  }
}