package ar.edu.utn.frba.ddsi.ssr.dto.response;

import java.time.LocalDateTime;

/**
 * Una foto de la galería pública: la imagen (id del almacenamiento de fotos) con los datos de su entrega.
 * Sin datos de la persona donante.
 */
public record FotoDeEntrega(
        String fotoId,
        String subcategoria,
        String cantidad,
        String entidad,
        LocalDateTime fechaEntrega
) {
}
