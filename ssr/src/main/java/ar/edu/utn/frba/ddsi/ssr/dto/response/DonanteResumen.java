package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Donante tal como lo devuelven GET /donantes/buscar y POST /donantes/deposito de donaciones-service. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DonanteResumen(
        Long id,
        String nombre,       // nombre o razón social
        String documento,
        String direccion,
        String tipoPersona,  // HUMANA o JURIDICA
        String email,
        boolean tieneCuenta
) {
    public boolean esPersona() {
        return "HUMANA".equals(tipoPersona);
    }
}
