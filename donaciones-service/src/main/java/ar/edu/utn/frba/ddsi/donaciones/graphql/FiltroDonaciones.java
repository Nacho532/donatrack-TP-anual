package ar.edu.utn.frba.ddsi.donaciones.graphql;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.util.List;

/** Argumento "filtro" de la consulta donaciones (todos opcionales). Las fechas llegan como AAAA-MM-DD. */
public record FiltroDonaciones(List<EstadoDonacion> estados, Long donanteId, Long entidadId, Long categoriaId,
                               List<Long> subcategoriaIds, String registradaDesde, String registradaHasta) {}
