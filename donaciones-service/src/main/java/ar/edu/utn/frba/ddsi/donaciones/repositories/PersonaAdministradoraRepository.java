package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaAdministradora.PersonaAdministradora;

import java.util.List;
import java.util.Optional;

public interface PersonaAdministradoraRepository {
    PersonaAdministradora save(PersonaAdministradora administrador);
    List<PersonaAdministradora> findAll();
    Optional<PersonaAdministradora> findById(Long id);
    void delete(PersonaAdministradora administrador);
}
