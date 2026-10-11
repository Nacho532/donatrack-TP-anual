package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.util.List;

public record MarcadorImpactoDTO(
        Long entidadId,
        String razonSocial,
        String direccion,
        Double latitud,
        Double longitud,
        int cantidadEntregas,
        List<EntregaResumenDTO> ultimasEntregas
) {}
