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
        subcategoria.setNombre(limpiar(subcategoria.getNombre()));
        validarNombreLibre(subcategoria.getNombre(), categoriaReal, null);

        return subcategoriaRepository.save(subcategoria);
    }

    @Override
    public Subcategoria actualizar(Long id, Long categoriaId, Subcategoria subcategoriaActualizada) {
        Subcategoria subcategoriaExistente = obtenerPorIdYCategoria(id, categoriaId);
        String nombre = limpiar(subcategoriaActualizada.getNombre());
        validarNombreLibre(nombre, subcategoriaExistente.getCategoria(), id);

        subcategoriaExistente.setNombre(nombre);
        subcategoriaExistente.setDescripcion(subcategoriaActualizada.getDescripcion());

        return subcategoriaRepository.save(subcategoriaExistente);
    }

    @Override
    public void eliminar(Long id, Long categoriaId) {
        Subcategoria subcategoria = obtenerPorIdYCategoria(id, categoriaId);
        long donaciones = subcategoriaRepository.contarDonaciones(id) + subcategoriaRepository.contarDonacionesRegistradas(id);
        long necesidades = subcategoriaRepository.contarNecesidades(id);
        if (donaciones + necesidades > 0) {
            throw new IllegalStateException("La subcategoría \"" + subcategoria.getNombre() + "\" está en uso ("
                    + donaciones + (donaciones == 1 ? " donación" : " donaciones") + " y "
                    + necesidades + (necesidades == 1 ? " necesidad" : " necesidades") + "): no se puede eliminar.");
        }
        subcategoriaRepository.delete(subcategoria);
    }

    private Categoria validarExisteCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException("La categoría con ID " + categoriaId + " no existe."));
    }

    /**
     * El nombre no se puede repetir dentro de la misma categoría (sin distinguir mayúsculas), pero sí entre
     * categorías distintas: "Infantil" puede estar en Vestimenta y en Mobiliario.
     *
     * @param idActual la subcategoría que se está editando (puede conservar su propio nombre), o null al crear
     */
    private void validarNombreLibre(String nombre, Categoria categoria, Long idActual) {
        if (nombre == null || nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre de la subcategoría es obligatorio.");
        }
        subcategoriaRepository.findByNombreIgnoreCaseAndCategoriaId(nombre, categoria.getId())
                .filter(otra -> !otra.getId().equals(idActual))
                .ifPresent(otra -> {
                    throw new IllegalArgumentException("La categoría \"" + categoria.getNombre()
                            + "\" ya tiene una subcategoría llamada \"" + otra.getNombre() + "\".");
                });
    }

    private static String limpiar(String texto) {
        return texto == null ? null : texto.trim();
    }
}
