package ar.edu.utn.frba.ddsi.donaciones.repositories;
import java.util.UUID;
import java.util.Optional;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaAdministradora.PersonaAdministradora;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonaAdministradoraRepository extends JpaRepository<PersonaAdministradora, Long> {

    Optional<PersonaAdministradora> findByUsuarioId(UUID usuarioId);

    Optional<PersonaAdministradora> findFirstByEmailIgnoreCaseAndUsuarioIdIsNull(String email);
}
