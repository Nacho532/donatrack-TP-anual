package ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DestinatarioRepository extends JpaRepository<Destinatario, Long> {
}