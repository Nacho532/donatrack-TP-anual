package ar.edu.utn.frba.ddsi.donaciones.services.scheduler;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.NecesidadRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Renueva las necesidades recurrentes: cuando termina su período (semanal o mensual), reinicia el cupo para que
 * vuelvan a pedir la cantidad completa, sin que la entidad haga nada. Corre según necesidades.renovacion.cron
 * (por defecto, cada minuto: la consulta solo trae las que ya vencieron).
 */
@Component
public class RenovacionNecesidadesScheduler {

    private static final Logger log = LoggerFactory.getLogger(RenovacionNecesidadesScheduler.class);

    private final NecesidadRepository necesidadRepository;

    public RenovacionNecesidadesScheduler(NecesidadRepository necesidadRepository) {
        this.necesidadRepository = necesidadRepository;
    }

    @Scheduled(cron = "${necesidades.renovacion.cron:0 * * * * *}")
    @Transactional
    public void renovarPeriodosTerminados() {
        LocalDateTime ahora = LocalDateTime.now();
        List<Necesidad> vencidas = necesidadRepository.findRecurrentesConPeriodoTerminado(ahora);
        int renovadas = 0;
        for (Necesidad necesidad : vencidas) {
            if (necesidad.renovarSiTerminoElPeriodo(ahora)) {
                renovadas++;
                log.info("Necesidad recurrente {} renovada: vuelve a pedir {} hasta {}", necesidad.getId(),
                        necesidad.getCantidadRequerida().getValor(), necesidad.getFechaVencimiento());
            }
        }
        if (renovadas > 0) {
            log.info("Renovación de necesidades recurrentes: {} renovadas", renovadas);
        }
    }
}
