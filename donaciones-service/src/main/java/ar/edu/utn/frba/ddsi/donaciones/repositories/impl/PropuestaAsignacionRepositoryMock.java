package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.PropuestaAsignacionRepository;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PropuestaAsignacionRepositoryMock implements PropuestaAsignacionRepository {
    private Map<Long, ResultadoAsignacion> tablaPropuestas = new ConcurrentHashMap<>();
    @Override
    public void guardar(Long donacionId, ResultadoAsignacion resultado) {
        tablaPropuestas.put(donacionId, resultado);
    }

    @Override
    public ResultadoAsignacion buscarPorDonacionId(Long donacionId) {
        return tablaPropuestas.get(donacionId);
    }
}
