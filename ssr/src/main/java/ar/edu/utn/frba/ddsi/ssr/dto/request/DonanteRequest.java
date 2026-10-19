package ar.edu.utn.frba.ddsi.ssr.dto.request;

import lombok.Builder;

import java.util.List;
import java.util.UUID;

/**
 * Cuerpo de POST /donantes de donaciones-service (DatosRecibidosDonante).
 * Sirve para personas humanas y jurídicas: los campos que no aplican van en null.
 * Con @Builder cada formulario completa solo los suyos, sin depender del orden de 15 parámetros.
 */
@Builder
public record DonanteRequest(
        String tipoPersona,
        String nombre,
        String apellido,
        String fechaDeNacimiento,
        String genero,
        String razonSocial,
        String tipoEntidad,
        String rubro,
        String tipoDocumento,
        String documento,
        String direccion,
        List<MedioDeContactoRequest> mediosDeContacto,
        MedioDeContactoRequest medioPredeterminado,
        List<RepresentanteRequest> representantes,
        UUID usuarioId
) {
}
