package ar.edu.utn.frba.ddsi.logistica.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EntregaRepository {
    Optional<Entrega> findById(ObjectId id);

    Entrega save(Entrega entrega);
    List<Entrega> findByEntidad(Long entidadId, EstadoEntrega estado);
    List<Entrega> findFiltradas(EstadoEntrega estado, Boolean conFotos, LocalDateTime desde, Integer limite);
    List<Entrega> findByDonante(Long donanteId, EstadoEntrega estado);
}
