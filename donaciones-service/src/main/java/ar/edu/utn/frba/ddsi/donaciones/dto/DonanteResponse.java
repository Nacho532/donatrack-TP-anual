package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;

public record DonanteResponse(
        Long id,
        String nombre, // Aquí irá el nombre o la razón social según corresponda
        String documento,
        String direccion,
        TipoPersona tipoPersona,
        String email,        // email de contacto (es el usuario para ingresar)
        boolean tieneCuenta  // true si ya tiene usuario en authentication-service
) {
}