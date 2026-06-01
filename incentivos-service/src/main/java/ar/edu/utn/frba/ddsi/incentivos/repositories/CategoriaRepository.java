package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;

import java.util.Optional;

public interface CategoriaRepository {
    public Optional<Categoria> buscarPorId(long id);
    public Categoria buscarPorOrden(int orden);
    public void guardar(Categoria categoria);
    public Optional<Categoria> getSiguiente(Categoria categoriaActual);
}
