package ar.edu.utn.frba.ddsi.logistica.dto;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.UbicacionCamion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;

import java.time.LocalDateTime;

public record CamionEnRutaDTO(
        String rutaId,
        String entregaId,
        String patente,
        String carga,
        String destino,
        long paradasAntes,
        int avancePorcentaje,
        Double latitud,
        Double longitud,
        Double velocidad,
        LocalDateTime ultimaActualizacion
) {
    public CamionEnRutaDTO(Ruta ruta, Entrega mia) {
        this(
                ruta.getIdAsString(),
                mia.getIdAsString(),
                ruta.getCamion().getPatente(),
                descripcionCarga(mia.getDonacion()),
                mia.getDireccionDestino(),
                ruta.getEntregas().stream()
                        .filter(e -> e.getEstado() == EstadoEntrega.EN_TRASLADO && e.getOrden() < mia.getOrden())
                        .count(),
                (int) Math.round(ruta.calcularAvance() * 100),
                ubicacion(ruta) == null ? null : ubicacion(ruta).getLatitud(),
                ubicacion(ruta) == null ? null : ubicacion(ruta).getLongitud(),
                ubicacion(ruta) == null ? null : ubicacion(ruta).getVelocidad(),
                ubicacion(ruta) == null ? null : ubicacion(ruta).getFechaHora()
        );
    }

    private static UbicacionCamion ubicacion(Ruta ruta) {
        return ruta.getCamion().getUbicacionActual();
    }

    // "30 Sillas" en vez de "30.0 Sillas"
    private static String descripcionCarga(DonacionAEntregar d) {
        if (d == null) return "-";
        double c = d.getCantidad();
        String numero = c == Math.floor(c) ? String.valueOf((long) c) : String.valueOf(c);
        return numero + " " + d.getSubcategoria();
    }
}
