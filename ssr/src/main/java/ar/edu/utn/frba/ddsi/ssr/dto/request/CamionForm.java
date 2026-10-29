package ar.edu.utn.frba.ddsi.ssr.dto.request;

import ar.edu.utn.frba.ddsi.ssr.dto.response.CamionRespuesta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Alta y edición de un camión. Logística vuelve a validar y normaliza la patente ("ab 123-cd" → "AB123CD").
 */
@Getter
@Setter
@NoArgsConstructor
public class CamionForm {

    @NotBlank(message = "Ingresá la patente.")
    @Pattern(regexp = "^[A-Za-z0-9 -]{5,10}$", message = "Ingresá una patente de 5 a 10 letras y números, por ejemplo: AB123CD.")
    private String patente;

    @NotNull(message = "Ingresá el volumen de carga.")
    @Positive(message = "El volumen tiene que ser mayor a 0.")
    private Double capacidadVolumen;

    @NotNull(message = "Ingresá la altura.")
    @Positive(message = "La altura tiene que ser mayor a 0.")
    private Double altura;

    @NotNull(message = "Ingresá la capacidad de carga.")
    @Positive(message = "La capacidad de carga tiene que ser mayor a 0.")
    private Double capacidadCarga;

    public static CamionForm desde(CamionRespuesta camion) {
        CamionForm form = new CamionForm();
        form.setPatente(camion.patente());
        form.setCapacidadVolumen(camion.capacidadVolumen());
        form.setAltura(camion.altura());
        form.setCapacidadCarga(camion.capacidadCarga());
        return form;
    }

    public CamionRequest aRequest() {
        return new CamionRequest(patente.trim(), capacidadVolumen, altura, capacidadCarga);
    }
}
