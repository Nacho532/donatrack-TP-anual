package ar.edu.utn.frba.ddsi.donaciones.models.services.asignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PrioridadSubAtendidos implements AlgoritmoAsignacion{

    private final DonacionRepository donacionRepo;

    @Value("${asignacion.factor.suavizado:0.1}")
    private double factorSuavizado;

    public PrioridadSubAtendidos(DonacionRepository donacionRepo) {
        this.donacionRepo = donacionRepo;
    }


    @Override
    public Map<Necesidad, Double> puntuar(DonacionIndependiente donacion, List<Necesidad> necesidades) {
        Map<Necesidad, Double> puntajes = new HashMap<>();

        LocalDateTime haceUnTrimestre = LocalDateTime.now().minusMonths(3);
        Map<Long, Long> donacionesPorEntidad = donacionRepo.countDonacionesEntregadasPorEntidadDesde(haceUnTrimestre);

        for (Necesidad necesidad : necesidades) {
            Long entidadId = necesidad.getEntidad().getId();
            Long cantDonacionesTrimestre = donacionesPorEntidad.getOrDefault(entidadId, 0L);

            double puntajeFinal;

            if (cantDonacionesTrimestre == 0) {
                puntajeFinal = 1.0;
            } else {
                puntajeFinal = 1.0 / (factorSuavizado * cantDonacionesTrimestre);
                puntajeFinal = Math.min(puntajeFinal, 1.0);
            }

            puntajes.put(necesidad, puntajeFinal);
        }

        return puntajes;
    }
}

