package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.CodigoVinculoEvent;

public interface EnvioCodigoVinculoService {
  void enviar(CodigoVinculoEvent evento);
}
