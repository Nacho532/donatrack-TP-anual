package ar.edu.utn.frba.ddsi.logistica.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.EstadoCamion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.UbicacionCamion;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public interface CamionRepository {
    Optional<Camion> findById(ObjectId id);
    Camion save(Camion camion);
    void delete(Camion camion);
    List<Camion> findAll();
    List<Camion> findDisponibles();
    List<Camion> findByEstado(EstadoCamion estado);
    Optional<Camion> findByPatente(String patente);
    void actualizarEstado(ObjectId id, EstadoCamion estado);
    void actualizarUbicacion(ObjectId id, UbicacionCamion ubicacion);
    void actualizarDatos(ObjectId id, String patente, double capacidadVolumen, double altura, double capacidadCarga);
}
