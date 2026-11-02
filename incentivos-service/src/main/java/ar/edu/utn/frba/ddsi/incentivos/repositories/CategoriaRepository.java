package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    /** La primera categoría (Colaborador), donde empieza todo donante. */
    Optional<Categoria> findFirstByOrderByOrdenAsc();

    /** La categoría que sigue a la del orden dado, si hay. */
    Optional<Categoria> findFirstByOrdenGreaterThanOrderByOrdenAsc(int orden);

    List<Categoria> findAllByOrderByOrdenAsc();
}
