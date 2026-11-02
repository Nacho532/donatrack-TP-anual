package ar.edu.utn.frba.ddsi.incentivos.eventos;

/** Evento logistica.entrega.exitosa de logistica-service (mismos campos que lo leen donaciones y notificaciones). */
public record EntregaExitosaEvent(
        Long donacionId,
        Long entidadBeneficiariaId,
        Long donanteId,
        String patenteCamion,
        String fechaYHora
) {}
