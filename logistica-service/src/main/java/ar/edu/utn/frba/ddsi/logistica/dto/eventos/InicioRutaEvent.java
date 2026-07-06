package ar.edu.utn.frba.ddsi.logistica.dto.eventos;

import java.util.List;

public record InicioRutaEvent (
        Long rutaId,
        String linkSeguimiento,
        List<Long> entidadesBeneficiarias,
        List<Long> donantesIds
){}
