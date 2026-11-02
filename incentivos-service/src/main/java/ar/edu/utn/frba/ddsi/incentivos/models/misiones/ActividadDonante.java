package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.actividad.DonacionRegistrada;
import ar.edu.utn.frba.ddsi.incentivos.models.actividad.EntregaRecibida;

import java.util.List;

/**
 * Lo que hizo el donante desde que empezó su misión actual: sus donaciones y las entregas exitosas.
 * Cada condición calcula su progreso a partir de esto, así una misión no cuenta lo que ya se usó
 * para completar la anterior.
 */
public record ActividadDonante(List<DonacionRegistrada> donaciones, List<EntregaRecibida> entregas) {

    public ActividadDonante {
        donaciones = donaciones == null ? List.of() : List.copyOf(donaciones);
        entregas = entregas == null ? List.of() : List.copyOf(entregas);
    }

    public static ActividadDonante vacia() {
        return new ActividadDonante(List.of(), List.of());
    }
}
