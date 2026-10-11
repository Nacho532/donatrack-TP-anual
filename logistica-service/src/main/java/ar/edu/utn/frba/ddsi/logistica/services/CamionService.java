package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.EstadoCamion;
import org.bson.types.ObjectId;

import java.util.List;

public interface CamionService {
    List<Camion> obtenerTodos();
    Camion obtenerPorId(ObjectId id);
    Camion crear(Camion camion);
    Camion actualizar(ObjectId id, Camion camion);
    void eliminar(ObjectId id);
    List<Camion> obtenerPorEstado(EstadoCamion estado);
    Camion actualizarUbicacion(ObjectId id, Double latitud, Double longitud, Double velocidad);
}
