package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioResponse;

public interface DestinatarioService {
  DestinatarioResponse registrar(DestinatarioRequest request);
}