package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Entidad beneficiaria tal como la devuelve donaciones-service (GET /entidades-beneficiarias). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EntidadRespuesta(
        Long id,
        String razonSocial,
        String direccion,
        String telefono,
        List<Representante> representantes,
        Double latitud,      // null si no tiene ubicación cargada
        Double longitud,
        boolean tieneCuenta
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Representante(String nombre, String correoElectronico) {
    }

    public List<Representante> representantesOVacio() {
        return representantes == null ? List.of() : representantes;
    }

    /** Sin coordenadas la entidad no aparece en el mapa ni se puede ubicar en las rutas de entrega. */
    public boolean tieneUbicacion() {
        return latitud != null && longitud != null;
    }
}
