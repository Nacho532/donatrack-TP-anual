package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;

import java.util.List;

public record DatosRecibidosEntidadBeneficiaria(
        String razonSocial,
        String direccion,
        String telefono,
        List<Representante> representantes,
        Double latitud,
        Double longitud
) {
}