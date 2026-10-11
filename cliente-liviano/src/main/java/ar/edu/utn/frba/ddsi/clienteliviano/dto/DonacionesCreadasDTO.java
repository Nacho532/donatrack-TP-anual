package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.util.List;

public record DonacionesCreadasDTO(String mensaje, List<DonacionResumidaDTO> donacionesCreadasIds) {
    public int cantidad() {
        return donacionesCreadasIds == null ? 0 : donacionesCreadasIds.size();
    }
}