package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.models.misiones.MisionCompletada;
import ar.edu.utn.frba.ddsi.incentivos.models.rankings.RankingPersona;
import ar.edu.utn.frba.ddsi.incentivos.repositories.MisionCompletadaRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.RankingRepository;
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
    private RankingRepository rankingRepository;

    public RankingService(MisionCompletadaRepository misionCompletadaRepository, RankingRepository rankingRepository) {
        this.misionCompletadaRepository = misionCompletadaRepository;
        this.rankingRepository = rankingRepository;
    }

    @Scheduled(cron = "0 * * * * *")
    public void generarRankingMensual() {
        System.out.println("Ejecutando ranking mensual...");
        LocalDate mesAnterior = LocalDate.now().minusMonths(1);
        int year = mesAnterior.getYear();
        int month = mesAnterior.getMonthValue();
        List<RankingPersona> ranking = generarRanking(year, month);
        rankingRepository.guardar(year, month, ranking);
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

    public List<RankingPersona> obtenerRanking(int year, int month) {
        return rankingRepository.obtener(year, month);
    }
}

