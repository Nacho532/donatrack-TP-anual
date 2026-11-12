package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.VerificacionVinculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface VerificacionVinculoRepository extends JpaRepository<VerificacionVinculo, Long> {

    Optional<VerificacionVinculo> findByDonanteId(Long donanteId);

    /** La más reciente de la cuenta (una cuenta reclama un solo perfil, pero un pedido viejo puede quedar). */
    Optional<VerificacionVinculo> findFirstByUsuarioIdOrderByIdDesc(UUID usuarioId);
}
