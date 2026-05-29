package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository {
    Optional<Categoria> findById(Long id);
    Categoria save(Categoria categoria);
    void delete(Categoria categoria);
    List<Categoria> findAll();
    Optional<Categoria> findByNombre(String nombre);
}
