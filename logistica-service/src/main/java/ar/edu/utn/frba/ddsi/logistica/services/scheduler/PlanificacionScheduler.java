package ar.edu.utn.frba.ddsi.logistica.services.scheduler;

import ar.edu.utn.frba.ddsi.logistica.services.PlanificacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlanificacionScheduler {

    private static final Logger log = LoggerFactory.getLogger(PlanificacionScheduler.class);

    private final PlanificacionService planificacionService;

    public PlanificacionScheduler(PlanificacionService planificacionService) {
        this.planificacionService = planificacionService;
    }

    @Scheduled(cron = "${planificacion.cron:0 0 4 * * *}")
    public void ejecutarPlanificacionDiaria() {
        List<String> requestIds = planificacionService.planificarRutasDelDia();
        log.info("Cron 4 AM finalizado. Lotes de planificacion solicitados: {}", requestIds.size());
    }
}
