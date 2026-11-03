package ar.edu.utn.frba.ddsi.logistica.dto.planificador;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;

/**
 * Resumen de una ruta para el listado: camión, fecha, estado y cuántas entregas tiene y cómo terminaron.
 */
public record RutaResumenDTO(
        String id,
        String patenteCamion,
        String fecha,
        String estado,
        int cantidadEntregas,
        long entregadas,
        long noRecibidas
) {
    public RutaResumenDTO(Ruta ruta) {
        this(
                ruta.getId().toHexString(),
                ruta.getCamion().getPatente(),
                ruta.getFecha().toString(),
                ruta.getEstado().name(),
                ruta.getEntregas() == null ? 0 : ruta.getEntregas().size(),
                contar(ruta, EstadoEntrega.ENTREGADA),
                contar(ruta, EstadoEntrega.NO_RECIBIDA)
        );
    }

    private static long contar(Ruta ruta, EstadoEntrega estado) {
        return ruta.getEntregas() == null ? 0
                : ruta.getEntregas().stream().filter(e -> e != null && e.getEstado() == estado).count();
    }
}
