package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.List;

/** Perfil completo del donante de la sesión (GET /donantes/mi-perfil/datos de donaciones-service). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PerfilDonante(
        Long id,
        String tipoPersona,
        String nombre,
        String apellido,
        LocalDate fechaDeNacimiento,
        String genero,
        String tipoDocumento,
        String documento,
        String direccion,
        String razonSocial,
        String tipoEntidad,
        String rubro,
        String email,
        String telefono,
        String whatsapp,
        String medioPredeterminado,
        List<Representante> representantes
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Representante(String nombre, String correoElectronico) {}

    public boolean esPersona() {
        return "HUMANA".equals(tipoPersona);
    }

    public List<Representante> representantesOVacio() {
        return representantes == null ? List.of() : representantes;
    }
}
