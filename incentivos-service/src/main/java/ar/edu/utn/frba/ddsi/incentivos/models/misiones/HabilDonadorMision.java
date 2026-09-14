package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.ContextoDonacion;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@DiscriminatorValue("HABIL_DONADOR")
public class HabilDonadorMision extends CondicionMision{

    @Column(name = "cantidad_bienes_requeridos")
    private int cantidadBienesRequeridos;

    @Override
    public void actualizarProgreso(ProgresoMision progreso, ContextoDonacion contexto) {
        int nuevoAcumulado = contexto.getDonacionActual().getCantidadBienes();
        progreso.setAcumulado(nuevoAcumulado);
    }

    @Override
    public boolean seCumplio(ProgresoMision progreso) {
        return progreso.getAcumulado() >= cantidadBienesRequeridos;
    }
}
