package ar.edu.utn.frba.ddsi.ssr.dto.response;

import java.time.LocalDateTime;

/** Donación entregada en el último mes, para los destacados de la portada. fotoId es null si no tiene foto. */
public record EntregaDestacada(String subcategoria, String cantidad, String entidad, LocalDateTime fecha, String fotoId) {}
