package ar.edu.utn.frba.ddsi.donaciones.models.entities.utils;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
@NoArgsConstructor
@Embeddable
public class Cantidad {

    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    private UnidadMedida unidad;

    public Cantidad(BigDecimal valor, UnidadMedida unidad) {
        this.valor = valor;
        this.unidad = unidad;
    }
}
