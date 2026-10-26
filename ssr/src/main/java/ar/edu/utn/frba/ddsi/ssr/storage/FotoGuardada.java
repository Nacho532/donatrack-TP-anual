package ar.edu.utn.frba.ddsi.ssr.storage;

/**
 * Resultado de guardar una foto.
 *
 * @param id     identificador que asigna el almacenamiento; es lo que guardan los servicios
 * @param nombre nombre original del archivo, solo para mostrarlo
 */
public record FotoGuardada(String id, String nombre) {
}
