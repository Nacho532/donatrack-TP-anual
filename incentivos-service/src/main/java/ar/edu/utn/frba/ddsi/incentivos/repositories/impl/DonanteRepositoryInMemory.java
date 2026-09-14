package ar.edu.utn.frba.ddsi.incentivos.repositories.impl;

import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Donante;
import ar.edu.utn.frba.ddsi.incentivos.repositories.DonanteRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DonanteRepositoryInMemory implements DonanteRepository {
    private Map<UUID,Donante> donantes = new HashMap<>();

    @Override
    public Optional<Donante> buscarPorId(UUID id) {
        return Optional.ofNullable(donantes.get(id));
    }

    @Override
    public void guardar(Donante donante) {
        donantes.put(donante.getIdDonante(),donante);
    }
}
