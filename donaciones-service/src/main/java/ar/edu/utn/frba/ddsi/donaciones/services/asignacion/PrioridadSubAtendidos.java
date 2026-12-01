package ar.edu.utn.frba.ddsi.donaciones.services.asignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;


@Component
@Order(2)
public class PrioridadSubAtendidos implements AlgoritmoAsignacion{

    private final DonacionRepository donacionRepo;

    @Value("${asignacion.factor.suavizado:0.1}")
    private double factorSuavizado;

    public PrioridadSubAtendidos(DonacionRepository donacionRepo) {
        this.donacionRepo = donacionRepo;
    }

    @Override
    public String nombre() {
        return "Prioridad a entidades sub-atendidas";
    }

    @Override
    public double puntuar(DonacionIndependiente donacion, Necesidad necesidad) {

        LocalDateTime haceUnTrimestre = LocalDateTime.now().minusMonths(3);
        Long entidadId = necesidad.getEntidad().getId();

        long cantDonacionesTrimestre = donacionRepo.countDonacionesEntregadasAEntidadDesde(entidadId, haceUnTrimestre);
        return 1.0 / (1.0 + factorSuavizado * cantDonacionesTrimestre);

    }
}

