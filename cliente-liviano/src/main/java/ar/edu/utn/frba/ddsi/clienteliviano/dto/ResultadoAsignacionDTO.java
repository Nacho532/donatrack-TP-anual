package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.util.List;

public record ResultadoAsignacionDTO(
        boolean huboInterseccion,
        List<SugerenciaDTO> interseccion,
        List<List<SugerenciaDTO>> resultadosPorAlgoritmo
) {
    public boolean sinSugerencias() {
        boolean interseccionVacia = interseccion == null || interseccion.isEmpty();
        boolean algoritmosVacios = resultadosPorAlgoritmo == null
                || resultadosPorAlgoritmo.stream().allMatch(List::isEmpty);
        return interseccionVacia && algoritmosVacios;
    }
}
