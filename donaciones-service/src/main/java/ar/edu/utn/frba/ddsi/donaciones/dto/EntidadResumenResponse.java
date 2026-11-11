package ar.edu.utn.frba.ddsi.donaciones.dto;

/**
 * Entidad beneficiaria para el listado que ven los donantes (P13): solo datos públicos y cuántas necesidades tiene
 * abiertas. No incluye teléfono ni representantes (datos de contacto de personas).
 */
public record EntidadResumenResponse(
        Long id,
        String razonSocial,
        String direccion,
        long necesidadesActivas
) {}
