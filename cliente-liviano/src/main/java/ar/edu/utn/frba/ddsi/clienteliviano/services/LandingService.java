package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.DonacionDestacadaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.EntregaDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LandingService {

    private static final int CANTIDAD_DESTACADOS = 3;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM");

    private final LogisticaClientService logisticaClientService;
    private final EntidadClientService entidadClientService;

    public LandingService(LogisticaClientService logisticaClientService,
                          EntidadClientService entidadClientService) {
        this.logisticaClientService = logisticaClientService;
        this.entidadClientService = entidadClientService;
    }

    public List<DonacionDestacadaDTO> obtenerDestacados() {
        List<EntregaDTO> entregas = logisticaClientService.obtenerEntregasDestacadas(
                LocalDate.now().minusMonths(1), CANTIDAD_DESTACADOS);

        // Una consulta por entidad distinta, no por entrega
        Map<Long, String> nombres = new HashMap<>();

        return entregas.stream()
                .filter(EntregaDTO::tieneFotos)
                .map(e -> {
                    String entidad = nombres.computeIfAbsent(e.entidadBeneficiariaId(), id -> {
                        EntidadBeneficiariaDTO dto = entidadClientService.obtenerEntidad(id);
                        return dto != null ? dto.razonSocial() : "una entidad beneficiaria";
                    });
                    String fecha = e.fechaEntrega() != null ? " el " + e.fechaEntrega().format(FORMATO) : "";
                    return new DonacionDestacadaDTO(
                            e.id(),
                            "Entregado a " + entidad + fecha + ".",
                            e.descripcionCarga(),
                            e.fotosRecepcion().getFirst().rutaArchivo());
                })
                .toList();
    }
}
