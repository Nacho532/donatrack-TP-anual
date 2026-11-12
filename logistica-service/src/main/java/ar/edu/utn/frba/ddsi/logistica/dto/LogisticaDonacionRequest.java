package ar.edu.utn.frba.ddsi.logistica.dto;

import java.time.LocalDateTime;

public record LogisticaDonacionRequest(
        Long donacionId,
        Long entidadBeneficiariaId,
        Long donanteId,
        String razonSocialEntidad,
        String direccionEntrega,
        String telefonoEntidad,
        String subcategoria,
        double cantidad,
        String unidad,
        double volumenM3,
        LocalDateTime fechaAsignacion,
        Double latitud,  // ubicación de la entidad (F08); null si donaciones todavía no la tiene
        Double longitud
) {}
