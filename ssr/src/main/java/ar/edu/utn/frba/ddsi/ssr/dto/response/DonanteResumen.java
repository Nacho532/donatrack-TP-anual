package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;

/**
 * Donante tal como lo devuelven GET /donantes/{id}, GET /donantes/buscar y POST /donantes/deposito de donaciones-service.
 * Serializable porque viaja como atributo flash al mostrar una donación registrada.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DonanteResumen(
        Long id,
        String nombre,       // nombre o razón social
        String documento,
        String direccion,
        String tipoPersona,  // HUMANA o JURIDICA
        String email,
        boolean tieneCuenta
) implements Serializable {
    public boolean esPersona() {
        return "HUMANA".equals(tipoPersona);
    }
}
