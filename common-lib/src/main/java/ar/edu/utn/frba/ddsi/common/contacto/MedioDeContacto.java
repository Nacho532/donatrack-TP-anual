package ar.edu.utn.frba.ddsi.common.contacto;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Value object embebible: se persiste dentro de la fila de su dueño
 * (ej. medio predeterminado de persona_donante) o como fila de una
 * tabla de colección (ej. donante_medio_contacto).
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@Embeddable
public class MedioDeContacto {

    @Enumerated(EnumType.STRING)
    @Column(name = "medio", length = 20)
    private TipoMedioDeContacto medio;

    @Column(name = "contacto")
    private String contacto;

    public MedioDeContacto(TipoMedioDeContacto medio, String contacto) {
        this.medio = medio;
        this.contacto = contacto;
    }
}
