package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAsignacion;
import org.springframework.stereotype.Repository;

@Repository
public interface PropuestaAsignacionRepository {
    void guardar(Long donacionId, ResultadoAsignacion resultado);
    ResultadoAsignacion buscarPorDonacionId(Long donacionId);

}
