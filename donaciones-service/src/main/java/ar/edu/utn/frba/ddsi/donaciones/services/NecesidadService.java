package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.dto.NecesidadResponse;

import java.util.List;

public interface NecesidadService {

    /**
     * Una entidad solo puede cambiar sus propias necesidades: con rol ENTIDAD, la entidad tiene que ser la de la
     * cuenta del token (403 si no). La persona administradora puede cambiar las de cualquiera.
     */
    void verificarAcceso(Long entidadId, String usuarioId, String rol);


    NecesidadResponse getById(Long entidadId, Long necesidadId);

    List<NecesidadResponse> getByEntidadId(Long entidadId);

    NecesidadResponse create(Long entidadId, DatosRecibidosNecesidad datos);

    NecesidadResponse update(Long entidadId, Long necesidadId, DatosRecibidosNecesidad datos);

    void deleteById(Long entidadId, Long necesidadId);
}
