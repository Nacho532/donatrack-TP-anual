package ar.edu.utn.frba.ddsi.donaciones.models.services;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacionesIndependientes.DonacionesIndependientes;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.EstadoDonacion;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

public class SegmentadorDonacionesService {

    public List<Donacion> segmentar(DonacionesIndependientes
                                            donacionesIndependientes) {
        List<Bien> bienes = donacionesIndependientes.getBienes();
        validarBienes(bienes);

        Map<String, List<Bien>> bienesAgrupados = agruparBienesPorSegmentacion(bienes);

        List<Donacion> donaciones = new ArrayList<>();
        for (List<Bien> grupo : bienesAgrupados.values()) {
            donaciones.add(crearDonacionDesdeGrupo(grupo));
        }
        return donaciones;
    }


    private Map<String, List<Bien>> agruparBienesPorSegmentacion(List<Bien> bienes) {
        return bienes.stream()
                .collect(Collectors.groupingBy(this::generarClaveSegmentacion,
                        LinkedHashMap::new,
                        Collectors.toList()));
    }

    private String generarClaveSegmentacion(Bien bien) {
        StringBuilder clave = new StringBuilder();
        clave.append("SUB_").append(bien.getSubcategoria().getNombre());
        if (bien.esPerecedero() && bien.getFechaVencimiento() != null) {
            clave.append("_").append(bien.getFechaVencimiento());
        }
        if (bien.getEstado() != null) {
            clave.append("_").append(bien.getEstado().toString());
        }
        return clave.toString();
    }

    private Donacion crearDonacionDesdeGrupo(List<Bien> grupo) {
        Bien bienRef = grupo.getFirst();
        Cantidad cantidadTotal = sumarCantidadesDelGrupo(grupo);

        Donacion donacion = new Donacion();
        donacion.setSubcategoria(bienRef.getSubcategoria());
        donacion.setCantidad(cantidadTotal);  // ← Aquí va
        donacion.setEstado(EstadoDonacion.REGISTRADA);
        donacion.setFechaRegistro(LocalDateTime.now());

        if (bienRef.esPerecedero()) {
            donacion.setFechaVencimiento(bienRef.getFechaVencimiento());
        }

        return donacion;
    }

    private Cantidad sumarCantidadesDelGrupo(List<Bien> grupo) {
        BigDecimal total = BigDecimal.ZERO;
        for (Bien bien : grupo) {
            total = total.add(bien.getCantidad().getValor());
        }
        return new Cantidad(total, grupo.getFirst().getCantidad().getUnidad());
    }

    private void validarBienes(List<Bien> bienes) {
        if (bienes == null || bienes.isEmpty()) {
            throw new IllegalArgumentException("La lista de bienes no puede estar vacía");
        }
    }

    public Map<String, Integer> obtenerEstadisticas(List<Bien> bienes) {
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("Total bienes", bienes.size());
        stats.put("Perecederos", (int) bienes.stream().filter(Bien::esPerecedero).count());
        stats.put("No perecederos", (int) bienes.stream().filter(b -> !b.esPerecedero()).count());
        return stats;
    }

    public String obtenerClave(Bien bien) {
        return generarClaveSegmentacion(bien);
    }

    public String obtenerResumen(List<Bien> bienes, List<Donacion> donaciones) {
        return String.format("Bienes: %d | Donaciones: %d", bienes.size(), donaciones.size());
    }
}