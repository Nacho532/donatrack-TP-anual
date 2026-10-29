package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;

import java.util.List;

public record EntidadBeneficiariaResponse(
        Long id,
        String razonSocial,
        String direccion,
        String telefono,
        List<Representante> representantes,
        Double latitud,      // null si todavía no tiene ubicación cargada
        Double longitud,
        boolean tieneCuenta  // true si tiene usuario en authentication-service
) {
}
