package ar.edu.utn.frba.ddsi.donaciones.observers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;

public interface ObservadorRegistroDonante {
    void donanteRegistrado(PersonaDonante donante);
}
