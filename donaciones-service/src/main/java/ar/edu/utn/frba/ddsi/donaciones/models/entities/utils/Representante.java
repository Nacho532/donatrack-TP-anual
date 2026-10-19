package ar.edu.utn.frba.ddsi.donaciones.models.entities.utils;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Value object embebible (sólo nombre y forma de contacto, ver decisiones de
 * diseño). Cada dueño lo persiste en su propia tabla de colección:
 * entidad_representante (EntidadBeneficiaria) y
 * representante_donante_juridico (PersonaDonante).
 */
@Getter
@Setter
@NoArgsConstructor
@Embeddable
public class Representante {

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "correo_electronico")
    private String correoElectronico;

    public Representante(String nombre, String correoElectronico) {
        this.nombre = nombre;
        this.correoElectronico = correoElectronico;
    }
}
