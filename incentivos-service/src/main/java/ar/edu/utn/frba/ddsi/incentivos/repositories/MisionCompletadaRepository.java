package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.misiones.MisionCompletada;

import java.time.LocalDate;
import java.util.List;

public interface MisionCompletadaRepository {
    public void guardar(MisionCompletada misionCompletada);
    List<MisionCompletada> findByFechaBetween(LocalDate start, LocalDate end);
}
