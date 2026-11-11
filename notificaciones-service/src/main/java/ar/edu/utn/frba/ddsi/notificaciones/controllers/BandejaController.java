package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionBandejaResponse;
import ar.edu.utn.frba.ddsi.notificaciones.security.PerfilDeLaCuenta;
import ar.edu.utn.frba.ddsi.notificaciones.security.TokenInterceptor;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Bandeja del usuario que inició sesión (P17): sus notificaciones, de la más reciente a la más vieja. No recibe ids:
 * el destinatario sale del token (DONANTE o ENTIDAD), así nadie puede leer las de otro.
 */
@RestController
public class BandejaController {

  private final NotificacionService notificacionService;
  private final PerfilDeLaCuenta perfilDeLaCuenta;

  public BandejaController(NotificacionService notificacionService, PerfilDeLaCuenta perfilDeLaCuenta) {
    this.notificacionService = notificacionService;
    this.perfilDeLaCuenta = perfilDeLaCuenta;
  }

  @GetMapping("/api/v1/notificaciones/mias")
  public List<NotificacionBandejaResponse> mias(@RequestAttribute(TokenInterceptor.ROL) String rol,
                                                @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
    PerfilDeLaCuenta.Perfil perfil;
    try {
      perfil = perfilDeLaCuenta.de(rol, authorization);
    } catch (IllegalStateException e) {
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo verificar a quién corresponde la cuenta.");
    }
    if (perfil == null) {
      return List.of(); // la cuenta todavía no tiene perfil: no tiene notificaciones
    }
    return notificacionService.bandeja(perfil.tipo(), perfil.id());
  }
}
