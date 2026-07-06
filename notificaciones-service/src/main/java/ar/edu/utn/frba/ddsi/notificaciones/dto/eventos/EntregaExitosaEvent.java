package ar.edu.utn.frba.ddsi.notificaciones.dto.eventos;

public record EntregaExitosaEvent (
        Long donacionId,
        Long entidadBeneficiariaId,
        Long donanteId,
        String patenteCamion,
        String fechaYHora
){}
