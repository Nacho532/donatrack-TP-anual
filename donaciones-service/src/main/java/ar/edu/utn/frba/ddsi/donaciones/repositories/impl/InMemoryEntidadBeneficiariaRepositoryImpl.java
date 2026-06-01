package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryEntidadBeneficiariaRepositoryImpl implements EntidadBeneficiariaRepository {

    private final List<EntidadBeneficiaria> dbEntidades = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Optional<EntidadBeneficiaria> findById(Long id) {
        return dbEntidades.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    @Override
    public EntidadBeneficiaria save(EntidadBeneficiaria entidad) {
        if (entidad.getId() == null) {
            entidad.setId(generadorId.siguiente());
            dbEntidades.add(entidad);
            return entidad;
        }
        delete(entidad);
        dbEntidades.add(entidad);
        return entidad;
    }

    @Override
    public void delete(EntidadBeneficiaria entidad) {
        if (entidad.getId() == null) {
            return;
        }
        dbEntidades.removeIf(e -> e.getId().equals(entidad.getId()));
    }

    @Override
    public List<EntidadBeneficiaria> findAll() {
        return new ArrayList<>(dbEntidades);
    }

    @Override
    public Optional<EntidadBeneficiaria> findByRazonSocial(String razonSocial) {
        return dbEntidades.stream()
                .filter(e -> e.getRazonSocial().equalsIgnoreCase(razonSocial))
                .findFirst();
    }
}
