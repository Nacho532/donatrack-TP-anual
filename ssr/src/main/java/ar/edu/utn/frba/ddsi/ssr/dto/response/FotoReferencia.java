package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;

/** Foto asociada a una donación, tal como la devuelve donaciones-service: solo el id y el nombre original. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FotoReferencia(String archivoId, String nombre) implements Serializable {
}
