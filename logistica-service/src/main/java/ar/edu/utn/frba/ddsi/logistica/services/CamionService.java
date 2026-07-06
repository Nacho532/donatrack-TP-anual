package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.EstadoCamion;

import java.util.List;

public interface CamionService {
    List<Camion> obtenerTodos();
    Camion obtenerPorId(Long id);
    Camion crear(Camion camion);
    Camion actualizar(Long id, Camion camion);
    void eliminar(Long id);
    List<Camion> obtenerPorEstado(EstadoCamion estado);
    Camion actualizarUbicacion(Long id, double latitud, double longitud, double velocidad);
}
