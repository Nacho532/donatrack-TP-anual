package ar.edu.utn.frba.ddsi.donaciones.dto;

/**
 * Foto de un bien. El archivo lo guarda el SSR; acá llega solo la referencia.
 *
 * @param archivoId id que asignó el almacenamiento de fotos (opaco: donaciones no sabe dónde está la imagen)
 * @param nombre    nombre original del archivo, para mostrarlo
 */
public record FotoInputDTO(String archivoId, String nombre) {
}
