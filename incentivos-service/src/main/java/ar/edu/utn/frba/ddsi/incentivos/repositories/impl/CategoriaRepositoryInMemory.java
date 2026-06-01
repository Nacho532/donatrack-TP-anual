package ar.edu.utn.frba.ddsi.incentivos.repositories.impl;

import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.repositories.CategoriaRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Optional;

@Repository
public class CategoriaRepositoryInMemory implements CategoriaRepository {
    private HashMap<Long,Categoria> categorias = new HashMap<>();

    @Override
    public Optional<Categoria> buscarPorId(long id) {
        return Optional.ofNullable(categorias.get(id));
    }

    @Override
    public Categoria buscarPorOrden(int orden) {
        return categorias
                .values()
                .stream()
                .filter(c -> c.getOrden() == orden)
                .findFirst()
                .get();
    }

    @Override
    public Optional<Categoria> getSiguiente(Categoria categoriaActual){
        return categorias
                .values()
                .stream()
                .filter(c->c.getOrden() == categoriaActual.getOrden()+1)
                .findFirst();
    }

    @Override
    public void guardar(Categoria categoria) {
        categorias.put(categoria.getId(),categoria);
    }
}
