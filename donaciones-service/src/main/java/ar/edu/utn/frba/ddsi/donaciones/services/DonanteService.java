package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonante;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonanteResponse;

public interface DonanteService {

    DonanteResponse getById(Long id);

    DonanteResponse create(DatosRecibidosDonante donante);

    void deleteById(Long id);

    public DonanteResponse update(Long donanteId, DatosRecibidosDonante donanteDto);
}
