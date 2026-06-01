package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import java.util.List;
import java.util.Optional;

public interface EntidadBeneficiariaRepository {

    Optional<EntidadBeneficiaria> findById(Long id);

    EntidadBeneficiaria save(EntidadBeneficiaria entidad);

    void delete(EntidadBeneficiaria entidad);

    List<EntidadBeneficiaria> findAll();

    Optional<EntidadBeneficiaria> findByRazonSocial(String razonSocial);
}
