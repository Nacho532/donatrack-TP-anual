package ar.edu.utn.frba.ddsi.ssr.dto.response;

import java.util.List;

/** Una entidad beneficiaria con las entregas que recibió: un marcador del mapa y un ítem del listado. */
public record PuntoMapa(EntidadRespuesta entidad, List<EntregaPublica> entregas) {

    public boolean tieneUbicacion() {
        return entidad.tieneUbicacion();
    }
}
