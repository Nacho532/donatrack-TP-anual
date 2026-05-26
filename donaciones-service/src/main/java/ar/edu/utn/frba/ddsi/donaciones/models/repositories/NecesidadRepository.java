package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NecesidadRepository {
        List<Necesidad> findAll();
        Optional<Necesidad> findById(Long id);
        void guardar(Necesidad necesidad);
        List<Necesidad> findBySubcategoriaNombre(String nombreSubcategoria);
    }

