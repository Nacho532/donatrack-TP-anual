package ar.edu.utn.frba.ddsi.donaciones.dto;

import java.util.List;

public record DatosRecibidosDonaciones(
        Long donanteId,
        String descripcionGeneral,
        List<BienInputDTO> bienes // Lista de bienes que trae el donante
) {
}
