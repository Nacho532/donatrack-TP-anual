package ar.edu.utn.frba.ddsi.donaciones.dto;

import java.util.List;

public record DonacionesResponse(
        String mensaje,
        List<DonacionResumidaDTO> donacionesCreadasIds
) {}