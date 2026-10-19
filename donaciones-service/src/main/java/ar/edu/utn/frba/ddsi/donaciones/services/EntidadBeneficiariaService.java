package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosEntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.dto.EntidadBeneficiariaResponse;

import java.util.List;

public interface EntidadBeneficiariaService {

    EntidadBeneficiariaResponse getById(Long id);

    List<EntidadBeneficiariaResponse> getAll();

    EntidadBeneficiariaResponse create(DatosRecibidosEntidadBeneficiaria datos);

    EntidadBeneficiariaResponse update(Long id, DatosRecibidosEntidadBeneficiaria datos);

    void deleteById(Long id);
}
