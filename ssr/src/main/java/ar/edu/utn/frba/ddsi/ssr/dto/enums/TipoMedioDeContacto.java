package ar.edu.utn.frba.ddsi.ssr.dto.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Medios por los que se puede contactar a un donante. Coinciden con common-lib. */
@Getter
@RequiredArgsConstructor
public enum TipoMedioDeContacto {
    EMAIL("Email"),
    TELEFONO("Teléfono"),
    WHATSAPP("WhatsApp");

    private final String etiqueta;
}
