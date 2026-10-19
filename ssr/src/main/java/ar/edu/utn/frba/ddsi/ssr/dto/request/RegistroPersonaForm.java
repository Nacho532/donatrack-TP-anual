package ar.edu.utn.frba.ddsi.ssr.dto.request;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.Genero;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Registro de una persona humana donante. */
@Getter
@Setter
@NoArgsConstructor
public class RegistroPersonaForm extends RegistroDonanteForm {

    @NotBlank(message = "Ingresá tu nombre.")
    @Size(max = 100, message = "Usá hasta 100 caracteres.")
    private String nombre;

    @NotBlank(message = "Ingresá tu apellido.")
    @Size(max = 100, message = "Usá hasta 100 caracteres.")
    private String apellido;

    @NotBlank(message = "Ingresá tu DNI.")
    @Pattern(regexp = "^\\d{1,2}\\.?\\d{3}\\.?\\d{3}$", message = "Ingresá un DNI de 7 u 8 números, por ejemplo: 30111222.")
    private String documento;

    // El input type="date" envía la fecha como yyyy-MM-dd
    @NotNull(message = "Ingresá tu fecha de nacimiento.")
    @Past(message = "La fecha de nacimiento tiene que ser anterior a hoy.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaDeNacimiento;

    @NotNull(message = "Elegí una opción.")
    private Genero genero;

    @NotBlank(message = "Ingresá tu dirección.")
    @Size(max = 100, message = "Usá hasta 100 caracteres.")
    private String direccion;

    public DonanteRequest aDonanteRequest(UUID usuarioId) {
        List<MedioDeContactoRequest> medios = medios();
        return DonanteRequest.builder()
                .tipoPersona("HUMANA")
                .nombre(nombre.trim())
                .apellido(apellido.trim())
                .fechaDeNacimiento(fechaDeNacimiento.toString())
                .genero(genero.name())
                .tipoDocumento("DNI")
                .documento(documento)
                .direccion(direccion.trim())
                .mediosDeContacto(medios)
                .medioPredeterminado(medioPreferido(medios))
                .usuarioId(usuarioId)
                .build();
    }
}
