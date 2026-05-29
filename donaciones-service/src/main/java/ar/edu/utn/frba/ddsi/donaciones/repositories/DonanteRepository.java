package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;

import java.util.Optional;

public interface DonanteRepository {

    PersonaDonante save(PersonaDonante personaDonante);

    Optional<PersonaDonante> findById(Long id);

    void delete(PersonaDonante personaDonante);

    Optional<PersonaDonante> findByEmail(String email);

}
