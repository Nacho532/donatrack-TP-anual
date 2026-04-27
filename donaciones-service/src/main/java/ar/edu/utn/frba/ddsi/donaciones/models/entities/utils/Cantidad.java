package ar.edu.utn.frba.ddsi.donaciones.models.entities.utils;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class Cantidad {
    private BigDecimal valor;
    private UnidadMedida unidad;

    public Cantidad(BigDecimal valor, UnidadMedida unidad) {
        this.valor = valor;
        this.unidad = unidad;
    }
}
