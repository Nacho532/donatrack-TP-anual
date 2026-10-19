package ar.edu.utn.frba.ddsi.donaciones.dto.eventos;

public record EntregaFallidaEvent (
        Long donacionId,
        Long entidadBeneficiariaId,
        Long donanteId,
        String motivo
){}
