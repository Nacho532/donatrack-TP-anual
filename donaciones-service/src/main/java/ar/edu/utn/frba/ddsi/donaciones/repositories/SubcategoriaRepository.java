package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;

import java.util.List;
import java.util.Optional;

public interface SubcategoriaRepository {
    Optional<Subcategoria> findById(Long id);
    Subcategoria save(Subcategoria subcategoria);
    void delete(Subcategoria subcategoria);
    List<Subcategoria> findAll();
    List<Subcategoria> findByCategoriaId(Long categoriaId);
    Optional<Subcategoria> findByNombre(String nombre);
}
