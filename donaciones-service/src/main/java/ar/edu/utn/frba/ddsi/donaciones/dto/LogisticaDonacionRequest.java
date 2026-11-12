package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;

import java.time.LocalDateTime;

/**
 * Datos que Donaciones le envía a Logística cuando una donación queda ASIGNADA
 * a una entidad beneficiaria, para que Logística pueda incorporarla a la
 * próxima planificación de rutas.
 * <p>
 * Es un DTO plano (igual criterio que los eventos de dto.eventos y
 * los eventos de notificaciones): sólo viajan los datos primitivos que el otro
 * servicio necesita, nunca las entidades de dominio de Donaciones. Así
 * Logística no queda acoplada al modelo interno de Donaciones.
 */
public record LogisticaDonacionRequest(
        Long donacionId,
        Long entidadBeneficiariaId,
        Long donanteId,
        String razonSocialEntidad,
        String direccionEntrega,
        String telefonoEntidad,
        String subcategoria,
        double cantidad,
        UnidadMedida unidad,
        double volumenM3,
        LocalDateTime fechaAsignacion,
        Double latitud,  // ubicación de la entidad (F08); null si todavía no la tiene
        Double longitud
) {}
