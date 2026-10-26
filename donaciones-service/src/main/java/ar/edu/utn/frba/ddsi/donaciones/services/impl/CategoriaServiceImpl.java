package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.CategoriaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final SubcategoriaRepository subcategoriaRepository;

    public CategoriaServiceImpl(CategoriaRepository categoriaRepository, SubcategoriaRepository subcategoriaRepository) {
        this.categoriaRepository = categoriaRepository;
        this.subcategoriaRepository = subcategoriaRepository;
    }

    @Override
    public List<Categoria> obtenerTodas() {
        return categoriaRepository.findAll();
    }

    @Override
    public Categoria obtenerPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La categoría con ID " + id + " no existe."));
    }

    @Override
    public Categoria crear(Categoria categoria) {
        // Validación de negocio: no permitir categorías duplicadas con el mismo nombre
        categoria.setNombre(limpiar(categoria.getNombre()));
        validarNombreLibre(categoria.getNombre(), null);
        return categoriaRepository.save(categoria);
    }

    @Override
    public Categoria actualizar(Long id, Categoria categoriaActualizada) {
        Categoria categoriaExistente = obtenerPorId(id);
        categoriaActualizada.setNombre(limpiar(categoriaActualizada.getNombre()));
        validarNombreLibre(categoriaActualizada.getNombre(), id);

        // Actualizamos los campos mutables
        categoriaExistente.setNombre(categoriaActualizada.getNombre());
        categoriaExistente.setDescripcion(categoriaActualizada.getDescripcion());
        categoriaExistente.setRequiereEstado(categoriaActualizada.isRequiereEstado());
        categoriaExistente.setEsPerecedero(categoriaActualizada.isEsPerecedero());

        return categoriaRepository.save(categoriaExistente);
    }

    @Override
    public void eliminar(Long id) {
        Categoria categoria = obtenerPorId(id);
        long subcategorias = subcategoriaRepository.countByCategoriaId(id);
        if (subcategorias > 0) {
            throw new IllegalStateException("La categoría \"" + categoria.getNombre() + "\" tiene " + subcategorias
                    + (subcategorias == 1 ? " subcategoría" : " subcategorías") + ": eliminalas primero.");
        }
        categoriaRepository.delete(categoria);
    }

    /** El nombre de una categoría no se repite (sin distinguir mayúsculas); al editar puede conservar el suyo. */
    private void validarNombreLibre(String nombre, Long idActual) {
        if (nombre == null || nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }
        categoriaRepository.findByNombreIgnoreCase(nombre)
                .filter(otra -> !otra.getId().equals(idActual))
                .ifPresent(otra -> {
                    throw new IllegalArgumentException("Ya existe una categoría llamada \"" + otra.getNombre() + "\".");
                });
    }

    private static String limpiar(String texto) {
        return texto == null ? null : texto.trim();
    }
}
