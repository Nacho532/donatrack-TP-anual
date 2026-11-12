package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

/** Estado de una importación en segundo plano (GET /donantes/importaciones/{id} de donaciones-service). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ImportacionEstado(UUID id, String estado, String nombreArchivo, ImportacionResultado resultado, String mensaje) {

    public boolean enProceso() {
        return "EN_PROCESO".equals(estado);
    }

    public boolean fallida() {
        return "FALLIDA".equals(estado);
    }
}
