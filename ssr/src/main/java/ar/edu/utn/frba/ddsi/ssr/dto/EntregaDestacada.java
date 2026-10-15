package ar.edu.utn.frba.ddsi.ssr.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

/**
 * Entrega realizada que se muestra en la portada.
 * Toma solo los campos que usa la vista de la respuesta de GET /logistica-service/entregas; el resto se ignora.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EntregaDestacada(Donacion donacion, LocalDateTime fechaEntrega) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Donacion(String subcategoria, double cantidad) {
    }
}
