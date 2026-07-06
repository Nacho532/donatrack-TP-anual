package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.EstadoCamion;
import ar.edu.utn.frba.ddsi.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryCamionRepositoryImpl implements CamionRepository {

    private final List<Camion> dbCamiones = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Optional<Camion> findById(Long id) {
        return dbCamiones.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    @Override
    public Camion save(Camion camion) {
        if (camion.getId() == null) {
            camion.setId(generadorId.siguiente());
            dbCamiones.add(camion);
            return camion;
        }
        delete(camion);
        dbCamiones.add(camion);
        return camion;
    }

    @Override
    public void delete(Camion camion) {
        if (camion.getId() == null) {
            return;
        }
        dbCamiones.removeIf(c -> c.getId().equals(camion.getId()));
    }

    @Override
    public List<Camion> findAll() {
        return new ArrayList<>(dbCamiones);
    }

    @Override
    public List<Camion> findDisponibles() {
        return findByEstado(EstadoCamion.DISPONIBLE);
    }

    @Override
    public List<Camion> findByEstado(EstadoCamion estado) {
        return dbCamiones.stream()
                .filter(c -> c.getEstado() == estado)
                .toList();
    }

    @Override
    public Optional<Camion> findByPatente(String patente) {
        return dbCamiones.stream()
                .filter(c -> c.getPatente().equalsIgnoreCase(patente))
                .findFirst();
    }
}
