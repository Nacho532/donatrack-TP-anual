package ar.edu.utn.frba.ddsi.logistica.dto.planificador;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;

public record RutaResumenDTO(
        String id,
        String patenteCamion,
        String fecha,
        String estado
) {

    public RutaResumenDTO(Ruta ruta) {
        this(
                ruta.getId().toHexString(),
                ruta.getCamion().getPatente(),
                ruta.getFecha().toString(),
                ruta.getEstado().name()
        );
    }
}