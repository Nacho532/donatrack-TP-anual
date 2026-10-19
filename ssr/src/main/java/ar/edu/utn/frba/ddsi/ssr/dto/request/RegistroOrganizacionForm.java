package ar.edu.utn.frba.ddsi.ssr.dto.request;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.TipoEntidad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

/**
 * Registro de una persona jurídica donante. Quien crea la cuenta queda como su representante
 * (nombre + email de la cuenta); los demás se agregan después.
 */
@Getter
@Setter
@NoArgsConstructor
public class RegistroOrganizacionForm extends RegistroDonanteForm {

    @NotBlank(message = "Ingresá la razón social.")
    @Size(max = 100, message = "Usá hasta 100 caracteres.")
    private String razonSocial;

    @NotBlank(message = "Ingresá el CUIT.")
    @Pattern(regexp = "^\\d{2}-?\\d{8}-?\\d$", message = "Ingresá un CUIT de 11 números, por ejemplo: 30-71234567-8.")
    private String cuit;

    @NotNull(message = "Elegí el tipo de organización.")
    private TipoEntidad tipoEntidad;

    @NotBlank(message = "Ingresá el rubro.")
    @Size(max = 100, message = "Usá hasta 100 caracteres.")
    private String rubro;

    @NotBlank(message = "Ingresá la dirección.")
    @Size(max = 100, message = "Usá hasta 100 caracteres.")
    private String direccion;

    @NotBlank(message = "Ingresá tu nombre y apellido.")
    @Size(max = 100, message = "Usá hasta 100 caracteres.")
    private String nombreRepresentante;

    public DonanteRequest aDonanteRequest(UUID usuarioId) {
        List<MedioDeContactoRequest> medios = medios();
        return DonanteRequest.builder()
                .tipoPersona("JURIDICA")
                .razonSocial(razonSocial.trim())
                .tipoEntidad(tipoEntidad.name())
                .rubro(rubro.trim())
                .tipoDocumento("CUIT")
                .documento(cuit)
                .direccion(direccion.trim())
                .mediosDeContacto(medios)
                .medioPredeterminado(medioPreferido(medios))
                .representantes(List.of(new RepresentanteRequest(nombreRepresentante.trim(), emailNormalizado())))
                .usuarioId(usuarioId)
                .build();
    }
}
