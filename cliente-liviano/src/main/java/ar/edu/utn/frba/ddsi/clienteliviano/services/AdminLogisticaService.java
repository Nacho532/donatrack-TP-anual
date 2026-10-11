package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminLogisticaService {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");


    private final LogisticaClientService logisticaClientService;
    private final EntidadClientService entidadClientService;

    public AdminLogisticaService(LogisticaClientService logisticaClientService, EntidadClientService entidadClientService) {
        this.logisticaClientService = logisticaClientService;
        this.entidadClientService = entidadClientService;
    }

    public List<CamionPanelDTO> obtenerPanelCamiones() {
        Map<String, RutaLivianaDTO> planificadas = porPatente(logisticaClientService.obtenerRutasPorEstado("PLANIFICADA"));
        Map<String, RutaLivianaDTO> enCurso = porPatente(logisticaClientService.obtenerRutasPorEstado("INICIADA"));

        return logisticaClientService.obtenerCamiones().stream()
                .map(c -> {
                    RutaLivianaDTO planificada = planificadas.get(c.patente());
                    RutaLivianaDTO actual = enCurso.get(c.patente());
                    return new CamionPanelDTO(
                            c.id(),
                            c.patente(),
                            c.estado(),
                            formatearCapacidades(c),
                            planificada != null ? planificada.id() : null,
                            planificada != null ? planificada.fecha() : null,
                            actual != null ? actual.id() : null);
                })
                .sorted(Comparator.comparing(CamionPanelDTO::patente))
                .toList();
    }

    private Map<String, RutaLivianaDTO> porPatente(List<RutaLivianaDTO> rutas) {
        return rutas.stream().collect(Collectors.toMap(
                RutaLivianaDTO::patenteCamion, r -> r, (primera, segunda) -> primera));
    }

    private String formatearCapacidades(CamionDTO c) {
        return "%s kg · %s m³ · %s m de altura".formatted(
                numero(c.capacidadCarga()), numero(c.capacidadVolumen()), numero(c.altura()));
    }

    // "1500" en vez de "1500.0"
    private String numero(double valor) {
        return valor == Math.floor(valor) ? String.valueOf((long) valor) : String.valueOf(valor);
    }
    public RutaParaIniciarDTO obtenerRutaParaIniciar(String rutaId) {
        RutaDetalleDTO ruta = logisticaClientService.obtenerRuta(rutaId);
        if (ruta == null) {
            return null;
        }

        Map<Long, String> nombresEntidades = entidadClientService.obtenerTodasLasEntidades().stream()
                .collect(Collectors.toMap(EntidadBeneficiariaDTO::id, EntidadBeneficiariaDTO::razonSocial, (a, b) -> a));

        List<EntregaDTO> entregas = ruta.entregas() != null ? ruta.entregas() : List.of();
        List<ParadaDTO> paradas = entregas.stream()
                .sorted(Comparator.comparingInt(EntregaDTO::orden))
                .map(e -> new ParadaDTO(
                        e.orden(),
                        nombresEntidades.getOrDefault(e.entidadBeneficiariaId(), "Entidad #" + e.entidadBeneficiariaId()),
                        e.direccionDestino(),
                        e.descripcionCarga()))
                .toList();

        return new RutaParaIniciarDTO(
                ruta.id(),
                ruta.camion() != null ? ruta.camion().patente() : "-",
                formatearFecha(ruta.fecha()),
                ruta.estado(),
                paradas);
    }
    private String formatearFecha(String fechaIso) {
        try {
            return LocalDate.parse(fechaIso).format(FORMATO_FECHA);
        } catch (RuntimeException e) {
            return fechaIso;
        }
    }
}
