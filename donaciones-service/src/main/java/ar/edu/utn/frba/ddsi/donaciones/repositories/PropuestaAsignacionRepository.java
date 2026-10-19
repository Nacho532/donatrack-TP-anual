package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAsignacion;


public interface PropuestaAsignacionRepository {
    void guardar(Long donacionId, ResultadoAsignacion resultado);
    ResultadoAsignacion buscarPorDonacionId(Long donacionId);

}
