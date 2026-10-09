package ar.edu.utn.frba.ddsi.logistica.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import org.bson.types.ObjectId;

import java.util.Optional;

public interface EntregaRepository {
    Optional<Entrega> findById(ObjectId id);

    Entrega save(Entrega entrega);
}
