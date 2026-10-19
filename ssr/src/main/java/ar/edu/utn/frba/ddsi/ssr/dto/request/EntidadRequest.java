package ar.edu.utn.frba.ddsi.ssr.dto.request;

import java.util.List;
import java.util.UUID;

/** Cuerpo de POST /entidades-beneficiarias de donaciones-service. La ubicación se carga después. */
public record EntidadRequest(
        String razonSocial,
        String direccion,
        String telefono,
        List<RepresentanteRequest> representantes,
        UUID usuarioId
) {
}
