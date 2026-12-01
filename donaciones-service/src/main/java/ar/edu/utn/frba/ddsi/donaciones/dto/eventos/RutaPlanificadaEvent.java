package ar.edu.utn.frba.ddsi.donaciones.dto.eventos;

import java.util.List;

/** Logística creó una ruta con estas donaciones (routing key logistica.ruta.planificada): pasan a LISTA_PARA_ENTREGAR. */
public record RutaPlanificadaEvent(
        String rutaId,
        List<Long> donacionIds
) {}
