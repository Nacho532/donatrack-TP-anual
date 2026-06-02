package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import java.util.List;
import java.util.Optional;


public interface NecesidadRepository {

    Optional<Necesidad> findById(Long id);

    Necesidad save(Necesidad necesidad);

    void delete(Necesidad necesidad);

    List<Necesidad> findAll();

    List<Necesidad> findByEntidadId(Long entidadId);

    List<Necesidad> findBySubcategoriaNombre(String nombreSubcategoria);
    List<Necesidad> findBySubcategoriaId(Long subcategoriaId);
}

