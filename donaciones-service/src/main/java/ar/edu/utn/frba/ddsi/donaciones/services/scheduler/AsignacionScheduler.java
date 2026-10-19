package ar.edu.utn.frba.ddsi.donaciones.services.scheduler;



import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.services.asignacion.AsignacionService;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AsignacionScheduler {
    private final AsignacionService asignacionService;

    public AsignacionScheduler(AsignacionService asignacionService) {
        this.asignacionService = asignacionService;
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void ejecutarMatchmaking(){
        int procesadas = asignacionService.procesarLoteDonacionesMasivo();
        System.out.println(("Cron 3 AM finalizado. Donaciones Procesadas: " + procesadas));
    }

}
