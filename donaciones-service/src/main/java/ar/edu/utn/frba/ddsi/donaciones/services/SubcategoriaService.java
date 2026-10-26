package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;

import java.util.List;

public interface SubcategoriaService {
    List<Subcategoria> obtenerPorCategoria(Long categoriaId);
    Subcategoria obtenerPorIdYCategoria(Long id, Long categoriaId);
    Subcategoria crear(Long categoriaId, Subcategoria subcategoria);
    Subcategoria actualizar(Long id, Long categoriaId, Subcategoria subcategoria);
    /** @throws IllegalStateException si la subcategoría la usan donaciones o necesidades */
    void eliminar(Long id, Long categoriaId);
}
