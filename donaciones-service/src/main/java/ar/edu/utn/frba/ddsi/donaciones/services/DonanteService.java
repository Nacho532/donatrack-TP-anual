package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.DonanteResponse;

public interface DonanteService {
    DonanteResponse getById(Long id);
}
