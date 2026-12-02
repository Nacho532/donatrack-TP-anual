package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.planificador.PlanRouteWebhookPayload;
import ar.edu.utn.frba.ddsi.logistica.dto.planificador.RouteResultWebhookDto;
import ar.edu.utn.frba.ddsi.logistica.dto.planificador.StopWebhookDto;
import ar.edu.utn.frba.ddsi.logistica.dto.eventos.RutaPlanificadaEvent;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.LogisticaEventPublisher;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.PlanificadorRutasClient;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.deposito.Deposito;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.DonacionPendienteRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.DepositoService;
import ar.edu.utn.frba.ddsi.logistica.services.PlanificacionService;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PlanificacionServiceImpl implements PlanificacionService {

    private static final Logger log = LoggerFactory.getLogger(PlanificacionServiceImpl.class);
    private static final int TAMANO_LOTE_MAXIMO = 100;

    private final DonacionPendienteRepository donacionPendienteRepository;
    private final CamionRepository camionRepository;
    private final RutaRepository rutaRepository;
    private final PlanificadorRutasClient planificadorRutasClient;
    private final LogisticaEventPublisher eventPublisher;
    private final DepositoService depositoService;

    public PlanificacionServiceImpl(DonacionPendienteRepository donacionPendienteRepository,
                                    CamionRepository camionRepository,
                                    RutaRepository rutaRepository,
                                    PlanificadorRutasClient planificadorRutasClient,
                                    LogisticaEventPublisher eventPublisher, DepositoService depositoService) {
        this.donacionPendienteRepository = donacionPendienteRepository;
        this.camionRepository = camionRepository;
        this.rutaRepository = rutaRepository;
        this.planificadorRutasClient = planificadorRutasClient;
        this.eventPublisher = eventPublisher;
        this.depositoService = depositoService;
    }

    @Override
    public List<String> planificarRutasDelDia() {
        List<DonacionAEntregar> pendientes = donacionPendienteRepository.obtenerPendientesParaPlanificar();
        List<Camion> disponibles = camionesSinRutaPendiente();

        if (pendientes.isEmpty() || disponibles.isEmpty()) {
            log.info("No hay donaciones pendientes ({}) o camiones sin ruta asignada ({}), no se solicita planificacion",
                    pendientes.size(), disponibles.size());
            return List.of();
        }

        List<String> requestIds = new ArrayList<>();

        int desde = 0;
        while (desde < pendientes.size()) {
            int hasta = Math.min(desde + TAMANO_LOTE_MAXIMO, pendientes.size());
            List<DonacionAEntregar> lote = pendientes.subList(desde, hasta);

            String requestId = UUID.randomUUID().toString();
            planificadorRutasClient.solicitarPlanificacion(requestId, lote, disponibles);
            requestIds.add(requestId);

            desde = hasta;
        }

        log.info("Planificacion solicitada en {} lote(s) para {} donaciones pendientes", requestIds.size(), pendientes.size());
        return requestIds;
    }
    /**
     * Camiones DISPONIBLE que todavía no tienen una ruta PLANIFICADA para hoy o mañana. Un camión sigue DISPONIBLE
     * hasta que el chofer inicia la ruta: sin este filtro, planificar de nuevo antes de esa salida le daría una
     * segunda ruta para el mismo día. Una ruta PLANIFICADA de días anteriores que nunca salió no lo bloquea.
     */
    private List<Camion> camionesSinRutaPendiente() {
        Set<ObjectId> conRuta = camionesConRutaPendiente();
        return camionRepository.findDisponibles().stream()
                .filter(c -> !conRuta.contains(c.getId()))
                .toList();
    }

    private Set<ObjectId> camionesConRutaPendiente() {
        LocalDate hoy = LocalDate.now();
        return rutaRepository.findByEstado(EstadoRuta.PLANIFICADA).stream()
                .filter(r -> r.getCamion() != null && r.getFecha() != null && !r.getFecha().isBefore(hoy))
                .map(r -> r.getCamion().getId())
                .collect(Collectors.toCollection(HashSet::new));
    }

    @Override
    public void procesarResultadoPlanificacion(PlanRouteWebhookPayload payload) {
        if (!"routing.completed".equals(payload.eventType())) {
            log.warn("Planificacion {} fallo: {}", payload.requestId(),
                    payload.error() != null ? payload.error().message() : "sin detalle");
            return;
        }

        Map<String, Camion> camionesPorId = camionRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getId().toString(), c -> c));


        Deposito depositoOrigen = depositoService.obtenerDeposito();
        // Con varios lotes (o dos planificaciones seguidas) el mismo camion puede venir en mas de una respuesta
        Set<ObjectId> camionesOcupados = camionesConRutaPendiente();

        for (RouteResultWebhookDto rutaResultado : payload.data().routes()) {
            Camion camion = camionesPorId.get(rutaResultado.truckId());
            if (camion == null) {
                log.warn("Camion {} no encontrado, se omite la ruta {}", rutaResultado.truckId(), rutaResultado.assignedRouteId());
                continue;
            }
            if (camionesOcupados.contains(camion.getId())) {
                log.warn("Camion {} ya tiene una ruta planificada, se omite la ruta {} (sus donaciones quedan pendientes)",
                        camion.getPatente(), rutaResultado.assignedRouteId());
                continue;
            }

            Ruta ruta = new Ruta(camion, depositoOrigen, LocalDate.now().plusDays(1));
            List<Long> asignadas = new ArrayList<>();

            for (StopWebhookDto parada : rutaResultado.stops()) {
                Long donacionId = Long.valueOf(parada.deliveryCode());
                DonacionAEntregar donacion = donacionPendienteRepository.findByDonacionId(donacionId).orElse(null);
                if (donacion == null) {
                    log.warn("Donacion {} ya no esta pendiente, se omite la parada", donacionId);
                    continue;
                }


                Entrega entrega = new Entrega(donacion, donacion.getEntidadBeneficiariaId(), donacion.getDonanteId(), donacion.getDireccionDestino(), parada.stopNumber(), camion.getPatente());
                ruta.agregarEntrega(entrega);
                asignadas.add(donacionId);

            }
            if (asignadas.isEmpty()) {
                log.warn("Ruta {} sin paradas validas, no se guarda", rutaResultado.assignedRouteId());
                continue;
            }
            Ruta guardada = rutaRepository.save(ruta);
            camionesOcupados.add(camion.getId());
            asignadas.forEach(donacionPendienteRepository::eliminar);
            // Por evento y no por HTTP: si donaciones está caído, el aviso espera en su cola y no se pierde
            eventPublisher.publicarRutaPlanificada(new RutaPlanificadaEvent(guardada.getIdAsString(), asignadas));
        }

        payload.data().unassignedDeliveries().forEach(u -> {
            Long donacionId = Long.valueOf(u.deliveryCode());
            DonacionAEntregar donacion = donacionPendienteRepository.findByDonacionId(donacionId).orElse(null);
            if (donacion == null) {
                return;
            }
            donacion.registrarFallo(u.reason());
            donacionPendienteRepository.guardar(donacion);
            if (donacion.isRequiereRevisionManual()) {
                log.warn("Donacion {} supero el maximo de intentos ({}), requiere revision manual: {}",
                        donacionId, donacion.getIntentosFallidos(), u.reason());
            } else {
                log.info("Donacion {} sin asignar (intento {}): {}", donacionId, donacion.getIntentosFallidos(), u.reason());
            }
        });
    }
}