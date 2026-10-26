package ar.edu.utn.frba.ddsi.ssr.dto.request;

import java.util.List;

/** Cuerpo de POST /donaciones de donaciones-service (DatosRecibidosDonaciones). */
public record DonacionRequest(
        Long donanteId,
        String descripcionGeneral,
        List<BienRequest> bienes
) {
}
