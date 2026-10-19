package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.AdministradorResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosAdministrador;

import java.util.List;

public interface PersonaAdministradoraService {
    AdministradorResponse create(DatosRecibidosAdministrador datos);
    List<AdministradorResponse> getAll();
    void deleteById(Long id);
}
