package ar.edu.utn.frba.ddsi.donaciones.services.asignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import java.util.List;
import java.util.Map;

public interface AlgoritmoAsignacion {
    double puntuar(DonacionIndependiente donacion, Necesidad necesidad);

    /** Nombre para mostrar junto a su ranking cuando los algoritmos no coinciden. */
    default String nombre() {
        return getClass().getSimpleName();
    }
}