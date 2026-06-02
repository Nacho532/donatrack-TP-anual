package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;

import java.util.List;
import java.util.Optional;

public interface DonanteRepository {

    PersonaDonante save(PersonaDonante personaDonante);

    Optional<PersonaDonante> findById(Long id);

    void delete(PersonaDonante personaDonante);

    Optional<PersonaDonante> findByEmail(String email);

    Optional<PersonaDonante> findByIdentificacion(TipoPersona tipoPersona, TipoDocumento tipoDocumento, String documento);

    List<PersonaDonante> findAll();

    List<PersonaDonante> findInactivos(int dias);
}
