package ar.edu.utn.frba.ddsi.logistica.infrastructure;

import ar.edu.utn.frba.ddsi.logistica.dto.planificador.DeliveryDto;
import ar.edu.utn.frba.ddsi.logistica.dto.planificador.PlanRouteRequestDto;
import ar.edu.utn.frba.ddsi.logistica.dto.planificador.PlanRouteResponseDto;
import ar.edu.utn.frba.ddsi.logistica.dto.planificador.TimeWindowDto;
import ar.edu.utn.frba.ddsi.logistica.dto.planificador.TruckDto;
import ar.edu.utn.frba.ddsi.logistica.dto.planificador.WarehouseDto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.deposito.Deposito;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
import ar.edu.utn.frba.ddsi.logistica.repositories.DepositoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Component
public class PlanificadorRutasHttpAdapter implements PlanificadorRutasClient {

    private static final Logger log = LoggerFactory.getLogger(PlanificadorRutasHttpAdapter.class);

    private final RestClient restClient;
    private final DepositoRepository depositoRepository;

    @Value("${route-generator.api.base-url}")
    private String baseUrl;

    @Value("${route-generator.api.key}")
    private String apiKey;

    public PlanificadorRutasHttpAdapter(DepositoRepository depositoRepository) {
        this.restClient = RestClient.create();
        this.depositoRepository = depositoRepository;
    }

    @Override
    public void solicitarPlanificacion(String requestId, List<DonacionAEntregar> donaciones, List<Camion> camionesDisponibles) {
        Deposito deposito = depositoRepository.obtener().orElse(null);
        if (deposito == null) {
            log.error("No se puede solicitar la planificacion: no hay un deposito cargado. Cargalo con POST /logistica-service/deposito.");
            return;
        }

        LocalDateTime inicioJornada = LocalDateTime.now().plusDays(1).withHour(8).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime finJornada = inicioJornada.withHour(18);

        PlanRouteRequestDto request = new PlanRouteRequestDto(
                requestId,
                new TimeWindowDto(
                        inicioJornada.toInstant(ZoneOffset.UTC).toString(),
                        finJornada.toInstant(ZoneOffset.UTC).toString()
                ),
                new WarehouseDto(deposito.getLatitud(), deposito.getLongitud(), deposito.getDireccion()),
                donaciones.stream().map(d -> mapearEntrega(d, deposito)).toList(),
                camionesDisponibles.stream().map(this::mapearCamion).toList()
        );

        try {
            PlanRouteResponseDto response = restClient.post()
                    .uri(baseUrl + "/plan-route")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(PlanRouteResponseDto.class);
            log.info("Planificacion solicitada, requestId={}, status={}", requestId, response != null ? response.status() : "desconocido");
        } catch (Exception e) {
            log.error("Error solicitando planificacion de rutas: {}", e.getMessage());
        }
    }

    private DeliveryDto mapearEntrega(DonacionAEntregar donacion, Deposito deposito) {
        double lat = donacion.getLatitud() != null ? donacion.getLatitud() : deposito.getLatitud();
        double lon = donacion.getLongitud() != null ? donacion.getLongitud() : deposito.getLongitud();

        return new DeliveryDto(
                donacion.getDonacionId().toString(),
                lat,
                lon,
                donacion.getDireccionDestino(),
                donacion.getCantidad() > 0 ? donacion.getCantidad() : 1,
                donacion.getVolumenM3() > 0 ? donacion.getVolumenM3() : 1
        );
    }

    private TruckDto mapearCamion(Camion camion) {
        return new TruckDto(
                camion.getId().toString(),
                camion.getCapacidadCarga(),
                camion.getCapacidadVolumen()
        );
    }
}
