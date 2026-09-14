package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.EstadoCamion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.UbicacionCamion;
import ar.edu.utn.frba.ddsi.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.services.CamionService;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CamionServiceImpl implements CamionService {

    private final CamionRepository camionRepository;

    public CamionServiceImpl(CamionRepository camionRepository) {
        this.camionRepository = camionRepository;
    }

    @Override
    public List<Camion> obtenerTodos() {
        return camionRepository.findAll();
    }

    @Override
    public Camion obtenerPorId(ObjectId id) { //
        return camionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El camión con ID " + id + " no existe."));
    }

    @Override
    public Camion crear(Camion camion) {
        if (camionRepository.findByPatente(camion.getPatente()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un camión con la patente: " + camion.getPatente());
        }
        return camionRepository.save(camion);
    }

    @Override
    public Camion actualizar(ObjectId id, Camion camionActualizado) {
        Camion camionExistente = obtenerPorId(id);

        camionExistente.setPatente(camionActualizado.getPatente());
        camionExistente.setCapacidadVolumen(camionActualizado.getCapacidadVolumen());
        camionExistente.setAltura(camionActualizado.getAltura());
        camionExistente.setCapacidadCarga(camionActualizado.getCapacidadCarga());

        return camionRepository.save(camionExistente);
    }

    @Override
    public void eliminar(ObjectId id) {
        Camion camion = obtenerPorId(id);
        camionRepository.delete(camion);
    }

    @Override
    public List<Camion> obtenerPorEstado(EstadoCamion estado) {
        return camionRepository.findByEstado(estado);
    }

    @Override
    public Camion actualizarUbicacion(ObjectId id, double latitud, double longitud, double velocidad) {
        Camion camion = obtenerPorId(id);
        camion.actualizarUbicacion(new UbicacionCamion(latitud, longitud, velocidad));
        return camionRepository.save(camion);
    }
}
