package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Donante;
import org.springframework.stereotype.Repository;

import java.util.Optional;

public interface DonanteRepository {
    public Optional<Donante> buscarPorId(long id);

    public void guardar(Donante donante);
}
