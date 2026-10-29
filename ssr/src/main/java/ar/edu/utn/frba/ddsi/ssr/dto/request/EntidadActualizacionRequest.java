package ar.edu.utn.frba.ddsi.ssr.dto.request;

import java.util.List;

/** Cuerpo de PUT /entidades-beneficiarias/{id} de donaciones-service. La cuenta (usuarioId) no se cambia. */
public record EntidadActualizacionRequest(
        String razonSocial,
        String direccion,
        String telefono,
        List<RepresentanteRequest> representantes,
        Double latitud,
        Double longitud
) {
}
