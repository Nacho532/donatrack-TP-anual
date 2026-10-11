package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.exception.UbicacionInvalidaException;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.EstadoCamion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.RegistroUbicacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.UbicacionCamion;
import ar.edu.utn.frba.ddsi.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.RegistroUbicacionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.CamionService;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CamionServiceImpl implements CamionService {

    private final CamionRepository camionRepository;
    private final RutaRepository rutaRepository;
    private final RegistroUbicacionRepository registroUbicacionRepository;

    public CamionServiceImpl(CamionRepository camionRepository, RutaRepository rutaRepository, RegistroUbicacionRepository registroUbicacionRepository) {
        this.camionRepository = camionRepository;
        this.rutaRepository = rutaRepository;
        this.registroUbicacionRepository = registroUbicacionRepository;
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
        obtenerPorId(id);
        camionRepository.actualizarDatos(id, camionActualizado.getPatente(), camionActualizado.getCapacidadVolumen(),
                camionActualizado.getAltura(), camionActualizado.getCapacidadCarga());
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(ObjectId id) {
        Camion camion = obtenerPorId(id);
        if (rutaRepository.existeConCamion(camion)) {
            throw new IllegalStateException("El camión " + camion.getPatente() + " tiene rutas asociadas y no puede eliminarse.");
        }
        camionRepository.delete(camion);
    }

    @Override
    public List<Camion> obtenerPorEstado(EstadoCamion estado) {
        return camionRepository.findByEstado(estado);
    }

    @Override
    public Camion actualizarUbicacion(ObjectId id, Double latitud, Double longitud, Double velocidad) {
        if (latitud == null || longitud == null || velocidad == null) {
            throw new UbicacionInvalidaException("El reporte debe incluir latitud, longitud y velocidad.");
        }
        Camion camion = obtenerPorId(id);
        UbicacionCamion nueva = new UbicacionCamion(latitud, longitud, velocidad);
        camion.actualizarUbicacion(nueva);

        camionRepository.actualizarUbicacion(id, nueva);
        registroUbicacionRepository.guardar(new RegistroUbicacion(id, nueva));
        return camion;
    }
}
