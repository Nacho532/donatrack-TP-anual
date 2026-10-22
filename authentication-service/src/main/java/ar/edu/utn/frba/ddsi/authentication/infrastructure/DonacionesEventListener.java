package ar.edu.utn.frba.ddsi.authentication.infrastructure;

import ar.edu.utn.frba.ddsi.authentication.dto.eventos.DonanteImportadoEvent;
import ar.edu.utn.frba.ddsi.authentication.services.AltaImportadaService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Interfaz entrante asincrónica: eventos de donaciones-service. No tiene lógica; si algo falla,
 * la excepción sube y aplica la política del listener (reintentos y, después, DLQ).
 */
@Component
public class DonacionesEventListener {

    private final AltaImportadaService altaImportadaService;

    public DonacionesEventListener(AltaImportadaService altaImportadaService) {
        this.altaImportadaService = altaImportadaService;
    }

    @RabbitListener(queues = "${donatrack.queues.donante-importado}")
    public void onDonanteImportado(DonanteImportadoEvent event) {
        altaImportadaService.crearCuenta(event);
    }
}
