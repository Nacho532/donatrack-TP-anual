package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.CamionRequest;
import ar.edu.utn.frba.ddsi.logistica.exception.CamionNoEncontradoException;
import ar.edu.utn.frba.ddsi.logistica.exception.UbicacionInvalidaException;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.EstadoCamion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.RegistroUbicacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.UbicacionCamion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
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
                .orElseThrow(() -> new CamionNoEncontradoException("El camión no existe. Puede que lo haya eliminado otra persona."));
    }

    @Override
    public Camion crear(CamionRequest request) {
        validar(request);
        String patente = normalizarPatente(request.patente());
        if (camionRepository.findByPatente(patente).isPresent()) {
            throw new IllegalArgumentException("Ya existe un camión con la patente " + patente + ".");
        }
        return camionRepository.save(new Camion(patente, request.capacidadVolumen(), request.altura(), request.capacidadCarga()));
    }


    @Override
    public Camion actualizar(ObjectId id, CamionRequest request) {
        obtenerPorId(id);
        validar(request);
        String patente = normalizarPatente(request.patente());
        boolean patenteDeOtro = camionRepository.findByPatente(patente)
                .filter(otro -> !otro.getId().equals(id))
                .isPresent();
        if (patenteDeOtro) {
            throw new IllegalArgumentException("Ya existe otro camión con la patente " + patente + ".");
        }
        camionRepository.actualizarDatos(id, patente, request.capacidadVolumen(), request.altura(), request.capacidadCarga());
        return obtenerPorId(id);
    }

    @Override
    public Camion cambiarEstado(ObjectId id, EstadoCamion nuevoEstado) {
        Camion camion = obtenerPorId(id);
        switch (nuevoEstado) {
            case FUERA_DE_SERVICIO -> {
                if (rutaRepository.existeConCamionEnEstado(camion, EstadoRuta.PLANIFICADA)) {
                    throw new IllegalStateException("El camión " + camion.getPatente()
                            + " tiene una ruta planificada; iniciala o esperá a que finalice antes de retirarlo.");
                }
                camion.ponerFueraDeServicio();
            }
            case DISPONIBLE -> camion.reactivar();
            default -> throw new IllegalStateException("El estado " + nuevoEstado + " lo asigna el sistema al iniciar o finalizar una ruta.");
        }
        camionRepository.actualizarEstado(id, camion.getEstado());
        return camion;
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
    private void validar(CamionRequest request) {
        if (request == null || request.patente() == null || request.patente().isBlank()) {
            throw new IllegalArgumentException("La patente es obligatoria.");
        }
        if (!positivo(request.capacidadCarga()) || !positivo(request.capacidadVolumen()) || !positivo(request.altura())) {
            throw new IllegalArgumentException("La capacidad de carga, el volumen y la altura deben ser mayores a cero.");
        }
    }

    private boolean positivo(Double valor) {
        return valor != null && valor > 0;
    }

    // "ab 123-cd" -> "AB123CD", así dos formas de escribir la misma patente no generan duplicados
    private String normalizarPatente(String patente) {
        return patente.replaceAll("[\\s-]", "").toUpperCase();
    }
}
