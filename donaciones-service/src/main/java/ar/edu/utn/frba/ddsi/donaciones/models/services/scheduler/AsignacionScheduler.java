package ar.edu.utn.frba.ddsi.donaciones.models.services.scheduler;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.services.asignacion.AsignacionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AsignacionScheduler {
    private final AsignacionService asignacionService;
    private final DonacionRepository donacionRepo;

    public AsignacionScheduler(AsignacionService asignacionService, DonacionRepository donacionRepo) {
        this.asignacionService = asignacionService;
        this.donacionRepo = donacionRepo;

    }

    @Scheduled(cron = "0 0 3 * * *")
    public void ejecutarMatchmaking(){
        donacionRepo.findByEstado(EstadoDonacion.EN_DEPOSITO)
                .forEach(asignacionService::ejecutar);
    }
}
