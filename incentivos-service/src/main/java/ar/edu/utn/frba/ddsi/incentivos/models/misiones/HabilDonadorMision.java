package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.ContextoDonacion;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class HabilDonadorMision implements CondicionMision{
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
