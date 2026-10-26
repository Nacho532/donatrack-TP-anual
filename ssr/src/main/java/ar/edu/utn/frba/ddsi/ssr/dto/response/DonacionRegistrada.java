package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;
import java.util.List;

/**
 * Respuesta de POST /donaciones: las donaciones independientes en las que se segmentó la carga
 * (una por subcategoría, vencimiento y nuevo/usado). Serializable porque viaja como atributo flash.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionRegistrada(
        String mensaje,
        List<DonacionCreada> donacionesCreadasIds
) implements Serializable {

    public List<DonacionCreada> donaciones() {
        return donacionesCreadasIds == null ? List.of() : donacionesCreadasIds;
    }
}
