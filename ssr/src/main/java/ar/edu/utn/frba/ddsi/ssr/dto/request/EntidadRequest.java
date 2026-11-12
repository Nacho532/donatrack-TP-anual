package ar.edu.utn.frba.ddsi.ssr.dto.request;

import java.util.List;
import java.util.UUID;

/** Cuerpo de POST /entidades-beneficiarias de donaciones-service. La ubicación es opcional (si no, la carga la administración). */
public record EntidadRequest(
        String razonSocial,
        String direccion,
        String telefono,
        List<RepresentanteRequest> representantes,
        UUID usuarioId,
        Double latitud,
        Double longitud
) {
}
