package ar.edu.utn.frba.ddsi.donaciones.services.scheduler;

import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InactividadScheduler {

    private static final Logger log = LoggerFactory.getLogger(InactividadScheduler.class);
    private static final int DIAS_INACTIVIDAD = 20;

    private final DonanteRepository donanteRepo;
    private final List<ObservadorDonaciones> observadores;

    public InactividadScheduler(DonanteRepository donanteRepo,
                                List<ObservadorDonaciones> observadores) {
        this.donanteRepo = donanteRepo;
        this.observadores = observadores;
    }

    /**
     * Una vez por día, a las 8:05 (hora de Argentina). Antes el cron era "* * 8 * * *": corría cada segundo entre las
     * 8:00 y las 8:59 y avisaba miles de veces. Se avisa una sola vez por período de inactividad: a quienes cumplieron
     * los 20 días sin actividad desde la corrida anterior (ventana de un día), no a todos los inactivos cada día.
     */
    @Scheduled(cron = "0 5 8 * * *", zone = "America/Argentina/Buenos_Aires")
    public void detectarDonantesInactivos() {

        log.info("Detectando donantes que cumplieron {} días sin actividad", DIAS_INACTIVIDAD);
        donanteRepo.findQueCumplieronInactividad(DIAS_INACTIVIDAD)
                .forEach(donante -> observadores.forEach(o -> o.donanteInactivo(donante)));
        log.info("Detección de donantes inactivos finalizada");
    }
}