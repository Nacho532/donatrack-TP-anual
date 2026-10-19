package ar.edu.utn.frba.ddsi.ssr.dto.request;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.TipoMedioDeContacto;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Medios de contacto de un donante (persona u organización).
 * El email de la cuenta siempre es un medio; teléfono y WhatsApp son opcionales.
 */
@Getter
@Setter
public abstract class RegistroDonanteForm extends RegistroCuentaForm {

    private static final String TELEFONO = "^$|^[0-9+()\\s-]{8,20}$";
    private static final String MENSAJE_TELEFONO = "Ingresá solo números, por ejemplo: 11 4567-8901.";

    @Pattern(regexp = TELEFONO, message = MENSAJE_TELEFONO)
    private String telefono;

    @Pattern(regexp = TELEFONO, message = MENSAJE_TELEFONO)
    private String whatsapp;

    @NotNull(message = "Elegí cómo preferís que te contactemos.")
    private TipoMedioDeContacto medioPredeterminado = TipoMedioDeContacto.EMAIL;

    @AssertTrue(message = "Completá el número del medio que elegiste como preferido.")
    public boolean isMedioPredeterminadoCompleto() {
        if (medioPredeterminado == TipoMedioDeContacto.TELEFONO) return tieneTexto(telefono);
        if (medioPredeterminado == TipoMedioDeContacto.WHATSAPP) return tieneTexto(whatsapp);
        return true;
    }

    protected List<MedioDeContactoRequest> medios() {
        List<MedioDeContactoRequest> medios = new ArrayList<>();
        medios.add(new MedioDeContactoRequest(TipoMedioDeContacto.EMAIL.name(), emailNormalizado()));
        if (tieneTexto(telefono)) {
            medios.add(new MedioDeContactoRequest(TipoMedioDeContacto.TELEFONO.name(), telefono.trim()));
        }
        if (tieneTexto(whatsapp)) {
            medios.add(new MedioDeContactoRequest(TipoMedioDeContacto.WHATSAPP.name(), whatsapp.trim()));
        }
        return medios;
    }

    protected MedioDeContactoRequest medioPreferido(List<MedioDeContactoRequest> medios) {
        return medios.stream()
                .filter(m -> m.medio().equals(medioPredeterminado.name()))
                .findFirst()
                .orElse(medios.getFirst());
    }
}
