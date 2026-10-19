package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.dto.NecesidadResponse;

import java.util.List;

public interface NecesidadService {

    NecesidadResponse getById(Long entidadId, Long necesidadId);

    List<NecesidadResponse> getByEntidadId(Long entidadId);

    NecesidadResponse create(Long entidadId, DatosRecibidosNecesidad datos);

    NecesidadResponse update(Long entidadId, Long necesidadId, DatosRecibidosNecesidad datos);

    void deleteById(Long entidadId, Long necesidadId);
}
