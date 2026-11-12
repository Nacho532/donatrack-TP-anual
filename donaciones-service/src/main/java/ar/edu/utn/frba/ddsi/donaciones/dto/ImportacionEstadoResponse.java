package ar.edu.utn.frba.ddsi.donaciones.dto;

import java.util.UUID;

/**
 * Estado de una importación en segundo plano (F06): EN_PROCESO, TERMINADA (con el resumen) o FALLIDA (con el motivo).
 */
public record ImportacionEstadoResponse(UUID id, String estado, String nombreArchivo,
                                        ImportacionDonantesResponse resultado, String mensaje) {

    public static ImportacionEstadoResponse enProceso(UUID id, String nombreArchivo) {
        return new ImportacionEstadoResponse(id, "EN_PROCESO", nombreArchivo, null, null);
    }

    public ImportacionEstadoResponse terminada(ImportacionDonantesResponse resultado) {
        return new ImportacionEstadoResponse(id, "TERMINADA", nombreArchivo, resultado, null);
    }

    public ImportacionEstadoResponse fallida(String mensaje) {
        return new ImportacionEstadoResponse(id, "FALLIDA", nombreArchivo, null, mensaje);
    }
}
