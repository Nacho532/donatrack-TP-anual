package ar.edu.utn.frba.ddsi.logistica.dto;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.UbicacionCamion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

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
        LocalDateTime ultimaActualizacion,
        String resumen
) {
    // Para donante y entidad: una entrada por cada entrega propia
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
                ubicacion(ruta) == null ? null : ubicacion(ruta).getFechaHora(),
                null
        );
    }

    // Para el admin: una entrada por ruta, con el resumen de todas sus entregas
    public static CamionEnRutaDTO resumenDeRuta(Ruta ruta) {
        List<Entrega> entregas = ruta.getEntregas();
        long resueltas = entregas.stream()
                .filter(e -> e.getEstado() != EstadoEntrega.EN_TRASLADO && e.getEstado() != EstadoEntrega.PENDIENTE)
                .count();
        String proximaParada = entregas.stream()
                .filter(e -> e.getEstado() == EstadoEntrega.EN_TRASLADO)
                .min(Comparator.comparingInt(Entrega::getOrden))
                .map(Entrega::getDireccionDestino)
                .orElse(null);

        String resumen = resueltas + " de " + entregas.size() + " entregas resueltas"
                + (proximaParada != null ? " · Próxima parada: " + proximaParada : "");

        UbicacionCamion u = ubicacion(ruta);
        return new CamionEnRutaDTO(
                ruta.getIdAsString(), null, ruta.getCamion().getPatente(), null, null, 0,
                (int) Math.round(ruta.calcularAvance() * 100),
                u == null ? null : u.getLatitud(),
                u == null ? null : u.getLongitud(),
                u == null ? null : u.getVelocidad(),
                u == null ? null : u.getFechaHora(),
                resumen);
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
