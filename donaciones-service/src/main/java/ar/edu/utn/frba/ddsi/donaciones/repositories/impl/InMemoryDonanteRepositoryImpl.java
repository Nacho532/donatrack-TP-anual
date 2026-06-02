package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryDonanteRepositoryImpl implements DonanteRepository {

    private final List<PersonaDonante> dbPersonasDonantes = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Optional<PersonaDonante> findById(Long id) {
        return dbPersonasDonantes.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    @Override
    public PersonaDonante save(PersonaDonante personaDonante) {
        if (personaDonante.getId() == null) {
            personaDonante.setId(generadorId.siguiente());
            dbPersonasDonantes.add(personaDonante);
            return personaDonante;
        }
        // Si ya existe la personaDonante, la actualizo eliminando la anterior y agregando la nueva
        delete(personaDonante);
        dbPersonasDonantes.add(personaDonante);
        return personaDonante;
    }

    @Override
    public Optional<PersonaDonante> findByEmail(String email) {
        return dbPersonasDonantes.stream()
                .filter(p -> p.getMedioPredeterminado() != null &&
                        email.equalsIgnoreCase(p.getMedioPredeterminado().getContacto()))
                .findFirst();
    }

    @Override
    public void delete(PersonaDonante personaDonante) {
        if (personaDonante.getId() == null) {
            return;
        }
        dbPersonasDonantes.removeIf(p -> p.getId().equals(personaDonante.getId()));
    }

    @Override
    public Optional<PersonaDonante> findByIdentificacion(TipoPersona tipoPersona, TipoDocumento tipoDocumento, String documento) {
        return dbPersonasDonantes.stream()
                .filter(p -> p.getTipoPersona() == tipoPersona &&
                        p.getTipoDocumento() == tipoDocumento && // <-- Comparación directa y segura con ==
                        documento.equals(p.getDocumento()))
                .findFirst();
    }

    @Override
    public List<PersonaDonante> findAll() {
        return new ArrayList<>(dbPersonasDonantes);
    }

    @Override
    public List<PersonaDonante> findInactivos(int dias) {
        LocalDateTime fechaLimite = LocalDateTime.now().minusDays(dias);
        return dbPersonasDonantes.stream()
                .filter(d -> d.getUltimaActividad() == null || d.getUltimaActividad().isBefore(fechaLimite))
                .toList();
    }
}
