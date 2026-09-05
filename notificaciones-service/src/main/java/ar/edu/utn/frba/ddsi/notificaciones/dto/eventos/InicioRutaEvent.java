package ar.edu.utn.frba.ddsi.notificaciones.dto.eventos;

import java.util.List;

public record InicioRutaEvent (
        String rutaId,
        String linkSeguimiento,
        List<Long> entidadesBeneficiariasIds,
        List<Long> donantesIds
){}
