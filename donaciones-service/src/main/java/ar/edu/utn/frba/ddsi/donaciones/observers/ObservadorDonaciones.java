package ar.edu.utn.frba.ddsi.donaciones.observers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;

public interface ObservadorDonaciones {

    void donacionAsignada(DonacionIndependiente donacion, Necesidad necesidadAsignada);

    void donanteInactivo(PersonaDonante donante);

    void rutaIniciada(DonacionIndependiente donacion, String linkSeguimiento);

    void entregaExitosa(DonacionIndependiente donacion, String camionPatente, String fechaHoraEvento);

    void entregaFallida(DonacionIndependiente donacion, String motivo);
}
