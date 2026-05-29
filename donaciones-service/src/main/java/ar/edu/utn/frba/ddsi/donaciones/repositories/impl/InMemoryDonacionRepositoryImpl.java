package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryDonacionRepositoryImpl implements DonacionRepository {

    private final List<Donacion> dbDonaciones = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Optional<Donacion> findById(Long id) {
        return dbDonaciones.stream()
                .filter(d -> d.getId().equals(id))
                .findFirst();
    }

    @Override
    public Donacion save(Donacion donacion) {
        if (donacion.getId() == null) {
            // Asignación crucial del ID secuencial autogenerado
            donacion.setId(generadorId.siguiente());
            dbDonaciones.add(donacion);
            return donacion;
        }
        // Si ya existe (tiene ID), simulamos un update eliminando la versión anterior y guardando la nueva
        delete(donacion);
        dbDonaciones.add(donacion);
        return donacion;
    }

    @Override
    public void delete(Donacion donacion) {
        if (donacion.getId() == null) {
            return;
        }
        dbDonaciones.removeIf(d -> d.getId().equals(donacion.getId()));
    }

    @Override
    public List<Donacion> findAll() {
        return new ArrayList<>(dbDonaciones);
    }
}
