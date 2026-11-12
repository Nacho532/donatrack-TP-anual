package ar.edu.utn.frba.ddsi.logistica.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public interface RutaRepository {
    Ruta save(Ruta ruta);
    List<Ruta> findAll();
    Optional<Ruta> findById(ObjectId id);
    List<Ruta> findByEstado(EstadoRuta estado);

    List<Ruta> findByChoferId(String choferId);
    List<Ruta> findIniciadasConEntregas(List<Entrega> entregas);
    boolean existeConCamion(Camion camion);
    boolean existeConCamionEnEstado(Camion camion, EstadoRuta estado);
}
