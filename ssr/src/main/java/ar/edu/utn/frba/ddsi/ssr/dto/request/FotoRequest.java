package ar.edu.utn.frba.ddsi.ssr.dto.request;

/**
 * Referencia a una foto ya guardada en el SSR (FotoInputDTO de donaciones-service).
 *
 * @param archivoId id que asignó el almacenamiento de fotos; la URL ({@code /fotos/{id}}) se arma al mostrarla
 * @param nombre    nombre original del archivo, solo para mostrarlo
 */
public record FotoRequest(String archivoId, String nombre) {
}
