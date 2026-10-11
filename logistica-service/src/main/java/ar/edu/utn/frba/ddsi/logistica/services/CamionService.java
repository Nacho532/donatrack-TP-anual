package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.CamionRequest;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.EstadoCamion;
import org.bson.types.ObjectId;

import java.util.List;

public interface CamionService {
    List<Camion> obtenerTodos();
    Camion obtenerPorId(ObjectId id);
    Camion crear(CamionRequest request);
    Camion actualizar(ObjectId id, CamionRequest request);
    Camion cambiarEstado(ObjectId id, EstadoCamion nuevoEstado);
    void eliminar(ObjectId id);
    List<Camion> obtenerPorEstado(EstadoCamion estado);
    Camion actualizarUbicacion(ObjectId id, Double latitud, Double longitud, Double velocidad);
}
