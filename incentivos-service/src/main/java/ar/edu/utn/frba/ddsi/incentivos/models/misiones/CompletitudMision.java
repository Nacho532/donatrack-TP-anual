package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.ContextoDonacion;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CompletitudMision implements CondicionMision{
    private int categoriasDistintas;

    @Override
    public void actualizarProgreso(ProgresoMision progreso, ContextoDonacion contexto) {

    }

    @Override
    public Boolean seCumplio(ProgresoMision progreso) {
        return null;
    }
}
