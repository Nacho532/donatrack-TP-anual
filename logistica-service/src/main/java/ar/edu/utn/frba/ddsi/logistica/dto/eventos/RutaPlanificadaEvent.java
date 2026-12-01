package ar.edu.utn.frba.ddsi.logistica.dto.eventos;

import java.util.List;

/**
 * Se creó una ruta con estas donaciones (routing key logistica.ruta.planificada). Donaciones las pasa a
 * LISTA_PARA_ENTREGAR. Viaja por RabbitMQ: si donaciones está caído, el mensaje lo espera en su cola.
 */
public record RutaPlanificadaEvent(
        String rutaId,
        List<Long> donacionIds
) {}
