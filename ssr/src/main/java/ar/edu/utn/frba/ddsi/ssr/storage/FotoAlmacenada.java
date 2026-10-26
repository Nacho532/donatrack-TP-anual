package ar.edu.utn.frba.ddsi.ssr.storage;

import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;

/**
 * Una foto lista para enviarla al navegador.
 *
 * @param contenido el archivo
 * @param tipo      tipo de la imagen (image/jpeg o image/png), detectado al guardarla, nunca el que mandó el navegador
 */
public record FotoAlmacenada(Resource contenido, MediaType tipo) {
}
