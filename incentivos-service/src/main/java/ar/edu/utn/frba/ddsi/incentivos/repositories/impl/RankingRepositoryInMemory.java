package ar.edu.utn.frba.ddsi.incentivos.repositories.impl;

import ar.edu.utn.frba.ddsi.incentivos.models.rankings.RankingPersona;
import ar.edu.utn.frba.ddsi.incentivos.repositories.RankingRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class RankingRepositoryInMemory implements RankingRepository {
    private Map<String, List<RankingPersona>> rankings = new HashMap<>();

    @Override
    public void guardar(int year, int month, List<RankingPersona> ranking) {
        rankings.put(year + "-" + month, ranking);
    }

    @Override
    public List<RankingPersona> obtener(int year, int month) {
        return rankings.getOrDefault(year + "-" + month, List.of());
    }
}