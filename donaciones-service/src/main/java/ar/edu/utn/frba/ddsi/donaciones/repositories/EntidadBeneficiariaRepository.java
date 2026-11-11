package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EntidadBeneficiariaRepository extends JpaRepository<EntidadBeneficiaria, Long> {

    Optional<EntidadBeneficiaria> findByRazonSocial(String razonSocial);

    /** Perfil vinculado a una cuenta de authentication-service (registro idempotente). */
    Optional<EntidadBeneficiaria> findByUsuarioId(UUID usuarioId);

    /** Listado para donantes (P13): todas o las que contienen el texto en la razón social, por nombre. */
    java.util.List<EntidadBeneficiaria> findAllByOrderByRazonSocialAsc();

    java.util.List<EntidadBeneficiaria> findByRazonSocialContainingIgnoreCaseOrderByRazonSocialAsc(String texto);
}
