package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface NecesidadRepository extends JpaRepository<Necesidad, Long> {

    List<Necesidad> findByEntidadId(Long entidadId);

    List<Necesidad> findBySubcategoriaNombre(String nombreSubcategoria);

    List<Necesidad> findBySubcategoriaId(Long subcategoriaId);
}
