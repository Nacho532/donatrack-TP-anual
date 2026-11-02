package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Donaciones Exitosas: lograr X donaciones recibidas con éxito por una entidad beneficiaria.
 * Se alimenta de las entregas exitosas que informa logistica-service.
 */
@Entity
@DiscriminatorValue(DonacionesExitosasMision.TIPO)
@NoArgsConstructor
public class DonacionesExitosasMision extends CondicionMision {

    public static final String TIPO = "DONACIONES_EXITOSAS";

    public DonacionesExitosasMision(int entregasExitosas) {
        super(entregasExitosas);
    }

    @Override
    public int progreso(ActividadDonante actividad, LocalDate hoy) {
        return actividad.entregas().size();
    }

    @Override
    public String descripcion() {
        return "Lográ que " + getObjetivo() + " de tus donaciones lleguen a una entidad beneficiaria.";
    }

    @Override
    public String tipo() {
        return TIPO;
    }
}
