
package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.EstadoDonacion;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DonacionRepository {
    Map<Long, Long> countDonacionesEntregadasPorEntidadDesde(LocalDateTime desde);
    List<Donacion> findByEstado(EstadoDonacion estado);
    Optional<Donacion> findById(Long id);
}
