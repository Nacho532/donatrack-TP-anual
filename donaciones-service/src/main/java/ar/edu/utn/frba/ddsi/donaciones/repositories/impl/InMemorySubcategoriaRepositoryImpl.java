package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class InMemorySubcategoriaRepositoryImpl implements SubcategoriaRepository {

    private final List<Subcategoria> dbSubcategorias = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Optional<Subcategoria> findById(Long id) {
        return dbSubcategorias.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    @Override
    public Subcategoria save(Subcategoria subcategoria) {
        if (subcategoria.getId() == null) {
            subcategoria.setId(generadorId.siguiente());
            dbSubcategorias.add(subcategoria);
            return subcategoria;
        }
        delete(subcategoria);
        dbSubcategorias.add(subcategoria);
        return subcategoria;
    }

    @Override
    public void delete(Subcategoria subcategoria) {
        if (subcategoria.getId() == null) {
            return;
        }
        dbSubcategorias.removeIf(s -> s.getId().equals(subcategoria.getId()));
    }

    @Override
    public List<Subcategoria> findAll() {
        return new ArrayList<>(dbSubcategorias);
    }

    @Override
    public List<Subcategoria> findByCategoriaId(Long categoriaId) {
        return dbSubcategorias.stream()
                .filter(s -> s.getCategoria() != null && s.getCategoria().getId().equals(categoriaId))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Subcategoria> findByNombre(String nombre) {
        return dbSubcategorias.stream()
                .filter(s -> s.getNombre().equalsIgnoreCase(nombre))
                .findFirst();
    }
}


