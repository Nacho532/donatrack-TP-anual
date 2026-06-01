package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.ContextoDonacion;

public interface CondicionMision {
    public boolean seCumplio(ProgresoMision progreso);
    public void actualizarProgreso(ProgresoMision progreso, ContextoDonacion contexto);
}
