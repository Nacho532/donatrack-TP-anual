package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.ContextoDonacion;
import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@Getter
public class RachaMision implements CondicionMision{

    private int mesesRachaNecesarios;

    @Override
    public void actualizarProgreso(ProgresoMision progreso, ContextoDonacion contexto) {
        if(existeDonacionMesPasado(contexto)){
            progreso.sumarProgreso();
        }
        else {
            progreso.setAcumulado(1);
        }
    }

    @Override
    public boolean seCumplio(ProgresoMision progreso) {
        return progreso.getAcumulado() >= mesesRachaNecesarios;
    }

    private boolean existeDonacionMesPasado(ContextoDonacion contexto){
        LocalDate mesPasado = contexto.getDonacionActual().getFecha().minusMonths(1);
        return fechasDonacionesPasadas(contexto)
                .stream()
                .anyMatch(f -> f.getMonth().equals(mesPasado.getMonth())
                    && f.getYear() == mesPasado.getYear());
    }

    private List<LocalDate> fechasDonacionesPasadas(ContextoDonacion contexto){
        return contexto
                .getHistorialDonante()
                .stream()
                .map(Donacion::getFecha)
                .toList();
    }
}
