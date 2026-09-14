package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.ContextoDonacion;
import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@DiscriminatorValue("RACHA")
public class RachaMision extends CondicionMision{

    @Column(name = "meses_racha_necesarios")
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
