package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.EntregaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.EntregaResumenDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.MarcadorImpactoDTO;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ImpactoService {

    private static final int ULTIMAS_ENTREGAS = 3;

    private final LogisticaClientService logisticaClientService;
    private final EntidadClientService entidadClientService;

    public ImpactoService(LogisticaClientService logisticaClientService,
                          EntidadClientService entidadClientService) {
        this.logisticaClientService = logisticaClientService;
        this.entidadClientService = entidadClientService;
    }

    public List<MarcadorImpactoDTO> obtenerMarcadores() {
        Map<Long, List<EntregaDTO>> entregasPorEntidad = logisticaClientService.obtenerEntregasEntregadas().stream()
                .filter(e -> e.entidadBeneficiariaId() != null)
                .collect(Collectors.groupingBy(EntregaDTO::entidadBeneficiariaId));

        if (entregasPorEntidad.isEmpty()) {
            return List.of();
        }

        return entidadClientService.obtenerTodasLasEntidades().stream()
                .filter(entidad -> entidad.latitud() != null && entidad.longitud() != null)
                .filter(entidad -> entregasPorEntidad.containsKey(entidad.id()))
                .map(entidad -> aMarcador(entidad, entregasPorEntidad.get(entidad.id())))
                .toList();
    }

    private MarcadorImpactoDTO aMarcador(EntidadBeneficiariaDTO entidad, List<EntregaDTO> entregas) {
        List<EntregaResumenDTO> ultimas = entregas.stream()
                .sorted(Comparator.comparing(EntregaDTO::fechaEntrega,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(ULTIMAS_ENTREGAS)
                .map(e -> new EntregaResumenDTO(e.descripcionCarga(), e.fechaEntrega()))
                .toList();

        return new MarcadorImpactoDTO(
                entidad.id(),
                entidad.razonSocial(),
                entidad.direccion(),
                entidad.latitud(),
                entidad.longitud(),
                entregas.size(),
                ultimas);
    }
}
