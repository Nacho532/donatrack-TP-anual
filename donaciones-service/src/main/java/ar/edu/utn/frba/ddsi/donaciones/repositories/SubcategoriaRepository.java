package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubcategoriaRepository extends JpaRepository<Subcategoria, Long> {
    List<Subcategoria> findByCategoriaId(Long categoriaId);

    long countByCategoriaId(Long categoriaId);

    // Usos de una subcategoría: si tiene alguno no se puede eliminar (la base lo impediría con un error genérico)
    @Query("select count(d) from DonacionIndependiente d where d.subcategoria.id = :subcategoriaId")
    long contarDonaciones(@Param("subcategoriaId") Long subcategoriaId);

    @Query("select count(d) from Donacion d where d.subcategoria.id = :subcategoriaId")
    long contarDonacionesRegistradas(@Param("subcategoriaId") Long subcategoriaId);

    @Query("select count(n) from Necesidad n where n.subcategoria.id = :subcategoriaId")
    long contarNecesidades(@Param("subcategoriaId") Long subcategoriaId);
    /** Subcategoría con ese nombre dentro de la categoría (sin distinguir mayúsculas): el nombre se repite solo entre categorías. */
    Optional<Subcategoria> findByNombreIgnoreCaseAndCategoriaId(String nombre, Long categoriaId);
}
