package ar.edu.utn.frba.ddsi.donaciones.observers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;

public interface ObservadorRegistroDonacion {
    void donacionRegistrada(PersonaDonante donante, DonacionIndependiente donacion);
}
