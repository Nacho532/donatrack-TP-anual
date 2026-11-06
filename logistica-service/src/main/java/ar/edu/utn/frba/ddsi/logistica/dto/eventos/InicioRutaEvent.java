package ar.edu.utn.frba.ddsi.logistica.dto.eventos;

import java.util.List;

public record InicioRutaEvent (
        String rutaId,
        String linkSeguimiento,
        List<Long> entidadesBeneficiariasIds,
        List<Long> donantesIds,
        List<Long> donacionIds // las donaciones de la ruta: donaciones las pasa a EN_TRASLADO
){}
