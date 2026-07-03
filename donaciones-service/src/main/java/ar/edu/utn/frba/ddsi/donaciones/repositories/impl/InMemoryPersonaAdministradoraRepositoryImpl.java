package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaAdministradora.PersonaAdministradora;
import ar.edu.utn.frba.ddsi.donaciones.repositories.PersonaAdministradoraRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryPersonaAdministradoraRepositoryImpl implements PersonaAdministradoraRepository {

    private final List<PersonaAdministradora> dbAdministradores = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public PersonaAdministradora save(PersonaAdministradora administrador) {
        if (administrador.getId() == null) {
            administrador.setId(generadorId.siguiente());
            dbAdministradores.add(administrador);
            return administrador;
        }
        delete(administrador);
        dbAdministradores.add(administrador);
        return administrador;
    }

    @Override
    public List<PersonaAdministradora> findAll() {
        return new ArrayList<>(dbAdministradores);
    }

    @Override
    public Optional<PersonaAdministradora> findById(Long id) {
        return dbAdministradores.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    @Override
    public void delete(PersonaAdministradora administrador) {
        if (administrador.getId() == null) {
            return;
        }
        dbAdministradores.removeIf(a -> a.getId().equals(administrador.getId()));
    }
}
