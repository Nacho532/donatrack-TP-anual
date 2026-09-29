package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionDetalleResponse;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notificaciones")
public class NotificacionController {

  private final NotificacionService notificacionService;

  public NotificacionController(NotificacionService notificacionService) {
    this.notificacionService = notificacionService;
  }

  /**
   * Crea una notificación por cada contacto del destinatario. Siempre 201: las notificaciones
   * quedan registradas; el campo "estado" de cada una dice si se envió (ENVIADA), si se va a
   * reintentar (REINTENTANDO) o si falló definitivamente (FALLIDA).
   */
  @PostMapping
  public ResponseEntity<List<NotificacionResponse>> notificar(@RequestBody NotificacionRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(notificacionService.notificar(request));
  }

  /** Historial de notificaciones de un destinatario, de la más reciente a la más vieja. */
  @GetMapping
  public List<NotificacionResponse> listar(@RequestParam TipoDestinatario tipoDestinatario,
                                           @RequestParam Long idDestinatario) {
    return notificacionService.listarPorDestinatario(tipoDestinatario, idDestinatario);
  }

  @GetMapping("/{id}")
  public NotificacionDetalleResponse obtener(@PathVariable String id) {
    return notificacionService.obtener(id);
  }
}
