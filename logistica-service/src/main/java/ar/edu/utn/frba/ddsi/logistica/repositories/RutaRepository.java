package ar.edu.utn.frba.ddsi.logistica.repositories;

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
    Optional<Ruta> findByEntregaId(ObjectId entregaId);
}
