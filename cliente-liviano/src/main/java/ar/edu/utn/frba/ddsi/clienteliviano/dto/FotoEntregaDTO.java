package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDateTime;

// Tarjeta de la galería pública de fotos-donaciones.html
public record FotoEntregaDTO(
        String urlFoto,
        String entidad,
        String carga,
        LocalDateTime fechaEntrega
) {}
