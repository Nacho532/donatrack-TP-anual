package ar.edu.utn.frba.ddsi.logistica.dto;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.UbicacionCamion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;

public record SeguimientoRutaResponse(
        Long rutaId,
        EstadoRuta estadoRuta,
        String camionPatente,
        UbicacionCamion ubicacionActual,
        double avance
) {}
