package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;

import java.time.LocalDate;

public record PatchDonacionDTO(
        Double cantidadTotal,
        UnidadMedida unidad,
        LocalDate fechaVencimiento,
        Boolean esNuevo,
        EstadoDonacion estado,
        String motivo,             // Necesario si se cambia de estado
        String usuarioResponsable, // Obligatorio para registrar la auditoría
        String camionPatente,      // Solo en ENTREGADA, para el comprobante
        String fechaHoraEvento,    // Solo en ENTREGADA, para el comprobante
        String linkSeguimiento     // Solo en EN_TRASLADO, para el aviso de inicio de ruta
) {}
