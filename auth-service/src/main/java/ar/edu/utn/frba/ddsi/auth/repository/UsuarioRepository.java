package ar.edu.utn.frba.ddsi.auth.repository;

import ar.edu.utn.frba.ddsi.auth.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    Optional<Usuario> findByMail(String mail);
    boolean existsByMail(String mail);
}
