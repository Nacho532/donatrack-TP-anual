package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.mensajeria;

import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.CodigoVinculoEvent;
import ar.edu.utn.frba.ddsi.notificaciones.services.EnvioCodigoVinculoService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Códigos de verificación de donaciones (F21). Sin lógica: si falla, reintentos y DLQ. */
@Component
public class VinculoEventListener {

  private final EnvioCodigoVinculoService envioCodigo;

  public VinculoEventListener(EnvioCodigoVinculoService envioCodigo) {
    this.envioCodigo = envioCodigo;
  }

  @RabbitListener(queues = "${donatrack.events.queues.codigo-vinculo}")
  public void onCodigoVinculo(CodigoVinculoEvent event) {
    envioCodigo.enviar(event);
  }
}
