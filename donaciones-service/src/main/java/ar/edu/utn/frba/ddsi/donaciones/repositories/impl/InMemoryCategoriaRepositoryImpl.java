package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryCategoriaRepositoryImpl implements CategoriaRepository {

    private final List<Categoria> dbCategorias = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Optional<Categoria> findById(Long id) {
        return dbCategorias.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    @Override
    public Categoria save(Categoria categoria) {
        if (categoria.getId() == null) {
            categoria.setId(generadorId.siguiente());
            dbCategorias.add(categoria);
            return categoria;
        }
        delete(categoria);
        dbCategorias.add(categoria);
        return categoria;
    }

    @Override
    public void delete(Categoria categoria) {
        if (categoria.getId() == null) {
            return;
        }
        dbCategorias.removeIf(c -> c.getId().equals(categoria.getId()));
    }

    @Override
    public List<Categoria> findAll() {
        return new ArrayList<>(dbCategorias);
    }

    @Override
    public Optional<Categoria> findByNombre(String nombre) {
        return dbCategorias.stream()
                .filter(c -> c.getNombre().equalsIgnoreCase(nombre))
                .findFirst();
    }
}
