package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

public class SegmentadorDonaciones {
/*
    public List<DonacionIndependiente> segmentar(List<Bien> bienes, Long donanteId, Long cargaId) {
        List<DonacionIndependiente> segmentadas = new ArrayList<>();

        for (Bien bien : bienes) {
            DonacionIndependiente compatible = null;

            for (DonacionIndependiente donacion : segmentadas) {
                if (sonCompatibles(bien, donacion)) {
                    compatible = donacion;
                    break;
                }
            }

            if (compatible != null) {
                BigDecimal cantidadActual = compatible.getCantidad().getValor();
                BigDecimal cantidadAAgregar = bien.getCantidad().getValor();
                BigDecimal cantidadTotal = cantidadActual.add(cantidadAAgregar);

                compatible.setCantidad(new Cantidad(cantidadTotal, compatible.getCantidad().getUnidad()));
            } else {
                DonacionIndependiente nuevaDonacion = new DonacionIndependiente(
                        null,
                        bien.getSubcategoria(),
                        new Cantidad(bien.getCantidad().getValor(), bien.getCantidad().getUnidad()),
                        bien.getFechaVencimiento()
                );
                segmentadas.add(nuevaDonacion);
            }
        }

        return segmentadas;
    }

    private boolean sonCompatibles(Bien bien, DonacionIndependiente donacion) {
        if (!bien.getSubcategoria().getNombre().equals(donacion.getSubcategoria().getNombre())) {
            return false;
        }

        if (bien.getCantidad().getUnidad() != donacion.getCantidad().getUnidad()) {
            return false;
        }

        boolean ambosSinVencimiento = bien.getFechaVencimiento() == null && donacion.getFechaVencimiento() == null;
        boolean mismoVencimiento = bien.getFechaVencimiento() != null && bien.getFechaVencimiento().equals(donacion.getFechaVencimiento());
        if (!ambosSinVencimiento && !mismoVencimiento) {
            return false;
        }

        Boolean bienEsNuevo = bien.getEstado() != null ? (bien.getEstado() == EstadoBien.NUEVO) : null;
        Boolean donacionEsNuevo = donacion.getEsNuevo();

        boolean ambosSinEstado = bienEsNuevo == null && donacionEsNuevo == null;
        boolean mismoEstado = bienEsNuevo != null && bienEsNuevo.equals(donacionEsNuevo);
        if (!ambosSinEstado && !mismoEstado) {
            return false;
        }

        return true;
    }
    */
}