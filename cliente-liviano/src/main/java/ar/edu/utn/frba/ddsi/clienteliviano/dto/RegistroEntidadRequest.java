package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.util.List;

public record RegistroEntidadRequest(
        String razonSocial,
        String direccion,
        String telefono,
        List<RepresentanteDTO> representantes,
        Double latitud,
        Double longitud
) {}
