package ar.edu.utn.frba.ddsi.clienteliviano.dto;

public record EntidadBeneficiariaDTO(
        Long id,
        String razonSocial,
        String direccion,
        String telefono,
        Double latitud,
        Double longitud
) {}
