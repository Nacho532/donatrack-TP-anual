package ar.edu.utn.frba.ddsi.logistica.dto.eventos;

public record EntregaFallidaEvent (
        Long donacionId,
        Long entidadBeneficiariaId,
        Long donanteId,
        String motivo
){}
