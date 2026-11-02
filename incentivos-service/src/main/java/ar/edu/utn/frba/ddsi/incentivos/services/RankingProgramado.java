package ar.edu.utn.frba.ddsi.incentivos.services;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.YearMonth;

/**
 * Flujo programado del ranking mensual. Está separado de {@link RankingService} para que la llamada a
 * {@code generar} pase por el proxy de Spring y corra en su transacción.
 */
@Component
public class RankingProgramado {

    private final RankingService rankingService;
    private final Clock reloj;

    public RankingProgramado(RankingService rankingService, Clock reloj) {
        this.rankingService = rankingService;
        this.reloj = reloj;
    }

    /** El día 1 de cada mes (00:05, hora de Argentina) se genera el ranking del mes que cerró. */
    @Scheduled(cron = "${incentivos.ranking.cron}", zone = "${incentivos.zona-horaria}")
    public void alCierreDelMes() {
        YearMonth cerrado = YearMonth.now(reloj).minusMonths(1);
        rankingService.generar(cerrado.getYear(), cerrado.getMonthValue());
    }

    /**
     * Si el servicio estaba apagado al cierre del mes, el proceso no corrió: al arrancar se genera el
     * ranking del mes anterior si todavía no existe.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void alArrancar() {
        YearMonth cerrado = YearMonth.now(reloj).minusMonths(1);
        if (!rankingService.existe(cerrado.getYear(), cerrado.getMonthValue())) {
            rankingService.generar(cerrado.getYear(), cerrado.getMonthValue());
        }
    }
}
