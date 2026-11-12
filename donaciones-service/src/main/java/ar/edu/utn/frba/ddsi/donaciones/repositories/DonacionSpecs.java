package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class DonacionSpecs {

    private DonacionSpecs() {}

    public static Specification<DonacionIndependiente> conFiltros(Long donanteId,
                                                                  Long entidadId,
                                                                  List<EstadoDonacion> estados,
                                                                  Long categoriaId,
                                                                  List<Long> subcategoriaIds) {
        return (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (donanteId != null) {
                condiciones.add(cb.equal(root.get("donante").get("id"), donanteId));
            }
            if (entidadId != null) { // la entidad de la necesidad a la que se asignó
                condiciones.add(cb.equal(root.get("necesidadConfirmada").get("entidad").get("id"), entidadId));
            }
            if (estados != null && !estados.isEmpty()) {
                condiciones.add(root.get("estado").in(estados));
            }
            if (categoriaId != null) {
                condiciones.add(cb.equal(root.get("subcategoria").get("categoria").get("id"), categoriaId));
            }
            if (subcategoriaIds != null && !subcategoriaIds.isEmpty()) {
                condiciones.add(root.get("subcategoria").get("id").in(subcategoriaIds));
            }
            return cb.and(condiciones.toArray(new Predicate[0]));
        };
    }
}
