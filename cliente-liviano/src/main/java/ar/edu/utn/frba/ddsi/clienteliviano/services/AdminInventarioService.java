package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.DonacionResumidaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.InventarioItemDTO;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class AdminInventarioService {

    // Lo que está físicamente en el depósito
    private static final List<String> ESTADOS_EN_DEPOSITO = List.of("EN_DEPOSITO", "ASIGNADA", "LISTA_PARA_ENTREGAR");

    private final DonacionClientService donacionClientService;

    public AdminInventarioService(DonacionClientService donacionClientService) {
        this.donacionClientService = donacionClientService;
    }

    public List<InventarioItemDTO> obtenerInventario() {
        return donacionClientService.obtenerPorEstados(ESTADOS_EN_DEPOSITO).stream()
                .map(InventarioItemDTO::desde)
                .sorted(Comparator.comparing(InventarioItemDTO::vencida).reversed()
                        .thenComparing(InventarioItemDTO::fechaVencimiento, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

}