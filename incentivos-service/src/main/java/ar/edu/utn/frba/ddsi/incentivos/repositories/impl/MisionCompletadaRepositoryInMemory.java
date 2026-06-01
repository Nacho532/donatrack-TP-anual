package ar.edu.utn.frba.ddsi.incentivos.repositories.impl;

import ar.edu.utn.frba.ddsi.incentivos.models.misiones.MisionCompletada;
import ar.edu.utn.frba.ddsi.incentivos.repositories.MisionCompletadaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class MisionCompletadaRepositoryInMemory implements MisionCompletadaRepository {
    private List<MisionCompletada> misionesCompletadas = new ArrayList<>();

    @Override
    public void guardar(MisionCompletada misionCompletada) {
            misionesCompletadas.add(misionCompletada);
    }

    @Override
    public List<MisionCompletada> findByFechaBetween(LocalDate start, LocalDate end) {
        return misionesCompletadas.stream()
                .filter(m -> !m.getCompletedAt().isBefore(start) && !m.getCompletedAt().isAfter(end))
                .collect(Collectors.toList());
    }

}
