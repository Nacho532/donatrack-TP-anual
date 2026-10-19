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

    @Scheduled(cron = "* * 8 * * *")
    public void detectarDonantesInactivos() {

        log.info("Detectando donantes inactivos (>{} días)", DIAS_INACTIVIDAD);
        donanteRepo.findInactivos(DIAS_INACTIVIDAD)
                .forEach(donante -> observadores.forEach(o -> o.donanteInactivo(donante)));
        log.info("Detección de donantes inactivos finalizada");
    }
}