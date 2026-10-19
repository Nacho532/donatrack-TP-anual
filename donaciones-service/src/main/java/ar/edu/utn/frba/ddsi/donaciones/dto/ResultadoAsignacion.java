package ar.edu.utn.frba.ddsi.donaciones.dto;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import lombok.Getter;

import java.util.List;
@Getter
public class ResultadoAsignacion {
    private final List<Necesidad> interseccion;
    private final List<List<Necesidad>> resultadosPorAlgoritmo;
    private final boolean huboInterseccion;


    public ResultadoAsignacion(List<Necesidad> interseccion, List<List<Necesidad>> resultadosPorAlgorito) {
        this.interseccion = interseccion;
        this.resultadosPorAlgoritmo = resultadosPorAlgorito;
        this.huboInterseccion = !interseccion.isEmpty();
    }
}
