package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.rankings.RankingPersona;

import java.util.List;

public interface RankingRepository {
    void guardar(int year, int month, List<RankingPersona> ranking);
    List<RankingPersona> obtener(int year, int month);
}