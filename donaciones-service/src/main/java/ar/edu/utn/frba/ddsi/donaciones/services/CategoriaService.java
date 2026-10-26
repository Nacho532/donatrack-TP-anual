package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;

import java.util.List;

public interface CategoriaService {
    List<Categoria> obtenerTodas();
    Categoria obtenerPorId(Long id);
    Categoria crear(Categoria categoria);
    Categoria actualizar(Long id, Categoria categoria);
    /** @throws IllegalStateException si la categoría todavía tiene subcategorías */
    void eliminar(Long id);
}
