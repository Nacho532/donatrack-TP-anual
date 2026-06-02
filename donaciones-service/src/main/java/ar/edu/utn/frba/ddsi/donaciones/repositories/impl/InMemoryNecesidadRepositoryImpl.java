package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryNecesidadRepositoryImpl implements NecesidadRepository {

    private final List<Necesidad> dbNecesidades = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Optional<Necesidad> findById(Long id) {
        return dbNecesidades.stream().filter(n -> n.getId().equals(id)).findFirst();
    }

    @Override
    public Necesidad save(Necesidad necesidad) {
        if (necesidad.getId() == null) {
            necesidad.setId(generadorId.siguiente());
            dbNecesidades.add(necesidad);
            return necesidad;
        }
        delete(necesidad);
        dbNecesidades.add(necesidad);
        return necesidad;
    }

    @Override
    public void delete(Necesidad necesidad) {
        if (necesidad.getId() == null) {
            return;
        }
        dbNecesidades.removeIf(n -> n.getId().equals(necesidad.getId()));
    }

    @Override
    public List<Necesidad> findAll() {
        return new ArrayList<>(dbNecesidades);
    }

    @Override
    public List<Necesidad> findByEntidadId(Long entidadId) {
        return dbNecesidades.stream()
                .filter(n -> n.getEntidad().getId().equals(entidadId))
                .toList();
    }

    @Override
    public List<Necesidad> findBySubcategoriaNombre(String nombreSubcategoria) {
        return dbNecesidades.stream()
                .filter(n -> n.getSubcategoria().getNombre().equalsIgnoreCase(nombreSubcategoria))
                .toList();
    }

    @Override
    public List<Necesidad> findBySubcategoriaId(Long subcategoriaId) {
        return dbNecesidades.stream()
                .filter(n -> n.getSubcategoria().getId().equals(subcategoriaId))
                .toList();
    }

}
