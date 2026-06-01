package ar.edu.utn.frba.ddsi.incentivos.repositories.impl;

import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.repositories.CategoriaRepository;

import java.util.HashMap;
import java.util.Optional;

public class CategoriaRepositoryInMemory implements CategoriaRepository {
    private HashMap<Long,Categoria> categorias = new HashMap<>();

    @Override
    public Optional<Categoria> buscarPorId(long id) {
        return Optional.ofNullable(categorias.get(id));
    }

    @Override
    public void guardar(Categoria categoria) {
        categorias.put(categoria.getId(),categoria);
    }
}
