package ar.edu.utn.frba.ddsi.donaciones.observers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;

public interface ObservadorDonaciones {

    void donacionAsignada(DonacionIndependiente donacion, Necesidad necesidadAsignada);

    void donanteInactivo(PersonaDonante donante);
}
