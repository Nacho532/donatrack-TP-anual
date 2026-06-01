package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.models.misiones.MisionCompletada;
import ar.edu.utn.frba.ddsi.incentivos.models.rankings.RankingPersona;
import ar.edu.utn.frba.ddsi.incentivos.repositories.MisionCompletadaRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
public class RankingService {
    private MisionCompletadaRepository misionCompletadaRepository;

    public RankingService(MisionCompletadaRepository misionCompletadaRepository) {
        this.misionCompletadaRepository = misionCompletadaRepository;
    }


    @Scheduled(cron = "0 * * * * *")
    public void generarRankingMensual() {
        System.out.println("Ejecutando ranking mensual...");
        LocalDate mesAnterior = LocalDate.now().minusMonths(1);
        generarRanking(mesAnterior.getYear(), mesAnterior.getMonthValue());
    }

    public List<RankingPersona> generarRanking(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        return misionCompletadaRepository
                .findByFechaBetween(start, end)
                .stream()
                .collect(Collectors.groupingBy(MisionCompletada::getDonorId))
                .entrySet().stream()
                .map(e -> new RankingPersona(
                        e.getValue().stream().findFirst().map(MisionCompletada::getNombre).orElse("Desconocido"),
                        e.getKey(),
                        e.getValue().size()
                ))
                .sorted(Comparator.comparingInt(RankingPersona::misionesCompletadas).reversed())
                .collect(Collectors.toList());
    }
}

