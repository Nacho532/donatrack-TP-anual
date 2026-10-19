package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.SubcategoriaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubcategoriaServiceImpl implements SubcategoriaService {

    private final SubcategoriaRepository subcategoriaRepository;
    private final CategoriaRepository categoriaRepository;

    public SubcategoriaServiceImpl(SubcategoriaRepository subcategoriaRepository,
                                   CategoriaRepository categoriaRepository) {
        this.subcategoriaRepository = subcategoriaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public List<Subcategoria> obtenerPorCategoria(Long categoriaId) {
        validarExisteCategoria(categoriaId);
        return subcategoriaRepository.findByCategoriaId(categoriaId);
    }

    @Override
    public Subcategoria obtenerPorIdYCategoria(Long id, Long categoriaId) {
        validarExisteCategoria(categoriaId);
        Subcategoria subcategoria = subcategoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La subcategoría con ID " + id + " no existe."));

        // Validación de consistencia: Verificar que la subcategoría realmente pertenezca a la categoría de la ruta
        if (!subcategoria.getCategoria().getId().equals(categoriaId)) {
            throw new IllegalArgumentException("La subcategoría con ID " + id + " no pertenece a la categoría con ID " + categoriaId);
        }
        return subcategoria;
    }

    @Override
    public Subcategoria crear(Long categoriaId, Subcategoria subcategoria) {
        Categoria categoriaReal = validarExisteCategoria(categoriaId);

        // Vinculamos la categoría extraída directamente desde la ruta URL
        subcategoria.setCategoria(categoriaReal);

        if (subcategoriaRepository.findByNombre(subcategoria.getNombre()).isPresent()) {
            throw new IllegalArgumentException("Ya existe una subcategoría con el nombre: " + subcategoria.getNombre());
        }

        return subcategoriaRepository.save(subcategoria);
    }

    @Override
    public Subcategoria actualizar(Long id, Long categoriaId, Subcategoria subcategoriaActualizada) {
        Subcategoria subcategoriaExistente = obtenerPorIdYCategoria(id, categoriaId);

        subcategoriaExistente.setNombre(subcategoriaActualizada.getNombre());
        subcategoriaExistente.setDescripcion(subcategoriaActualizada.getDescripcion());

        return subcategoriaRepository.save(subcategoriaExistente);
    }

    @Override
    public void eliminar(Long id, Long categoriaId) {
        Subcategoria subcategoria = obtenerPorIdYCategoria(id, categoriaId);
        subcategoriaRepository.delete(subcategoria);
    }

    private Categoria validarExisteCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException("La categoría con ID " + categoriaId + " no existe."));
    }
}

