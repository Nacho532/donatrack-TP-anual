package ar.edu.utn.frba.ddsi.ssr.dto.response;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoRuta;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;

/** Ruta del listado (GET /rutas de logistica-service). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RutaResumen(
        String id,
        String patenteCamion,
        LocalDate fecha,
        EstadoRuta estado,
        int cantidadEntregas,
        long entregadas,
        long noRecibidas,
        String choferId,
        String choferNombre
) {}
