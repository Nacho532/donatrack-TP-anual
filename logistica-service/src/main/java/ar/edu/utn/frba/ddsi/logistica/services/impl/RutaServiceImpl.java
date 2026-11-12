package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.CamionEnRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.SeguimientoRutaResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.eventos.InicioRutaEvent;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.DonacionesServiceClient;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.LogisticaEventPublisher;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RutaServiceImpl implements RutaService {

    private final RutaRepository rutaRepository;
    private final LogisticaEventPublisher eventPublisher;
    private final CamionRepository camionRepository;
    private final EntregaRepository entregaRepository;

    @Value("${logistica.seguimiento.base-url}")
    private String seguimientoBaseUrl;

    public RutaServiceImpl(RutaRepository rutaRepository, LogisticaEventPublisher eventPublisher, CamionRepository camionRepository, EntregaRepository entregaRepository) {
        this.rutaRepository = rutaRepository;
        this.eventPublisher = eventPublisher;
        this.camionRepository = camionRepository;
        this.entregaRepository = entregaRepository;
    }

    @Override
    public List<Ruta> obtenerTodas() {
        return rutaRepository.findAll();
    }

    @Override
    public Ruta obtenerPorId(ObjectId id) {
        return rutaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La ruta con ID " + id + " no existe."));
    }
    @Override
    public Ruta iniciarRecorrido(ObjectId id, String chofer) {
        Ruta ruta = obtenerPorId(id);
        ruta.iniciar(chofer);

        Ruta guardada = rutaRepository.save(ruta);
        camionRepository.actualizarEstado(guardada.getCamion().getId(), guardada.getCamion().getEstado());

        String linkSeguimiento = seguimientoBaseUrl + "/" + guardada.getId().toString();

        List<Long> entidadesIds = guardada.getEntregas().stream().map(Entrega::getEntidadBeneficiariaId).toList();
        List<Long> donantesIds = guardada.getEntregas().stream().map(Entrega::getDonanteId).toList();
        List<Long> donacionIds = guardada.getEntregas().stream()
                .filter(e -> e.getDonacion() != null).map(e -> e.getDonacion().getDonacionId()).toList();



        eventPublisher.publicarInicioRuta(new InicioRutaEvent(
                guardada.getId().toString(),
                linkSeguimiento,
                entidadesIds,
                donantesIds,
                donacionIds
        ));

        return guardada;
    }

    @Override
    public SeguimientoRutaResponse obtenerSeguimiento(ObjectId id) {
        Ruta ruta = obtenerPorId(id);
        return new SeguimientoRutaResponse(
                ruta.getId().toString(),
                ruta.getEstado().name(),
                ruta.getCamion().getPatente(),
                ruta.getCamion().getUbicacionActual(),
                ruta.calcularAvance()
        );
    }

    @Override
    public Ruta finalizarRuta(ObjectId id) {
        Ruta ruta = obtenerPorId(id);
        ruta.finalizar();
        Ruta guardada = rutaRepository.save(ruta);
        camionRepository.actualizarEstado(guardada.getCamion().getId(), guardada.getCamion().getEstado());
        return guardada;
    }

    @Override
    public List<Ruta> obtenerPorEstado(EstadoRuta estado) {
        return rutaRepository.findByEstado(estado);
    }

    @Override
    public List<CamionEnRutaDTO> obtenerActivasDelDonante(Long donanteId) {
        return armarTracking(entregaRepository.findByDonante(donanteId, EstadoEntrega.EN_TRASLADO));
    }

    @Override
    public List<CamionEnRutaDTO> obtenerActivasDeEntidad(Long entidadId) {
        return armarTracking(entregaRepository.findByEntidad(entidadId, EstadoEntrega.EN_TRASLADO));
    }

    @Override
    public List<CamionEnRutaDTO> obtenerTodasActivas() {
        return rutaRepository.findByEstado(EstadoRuta.INICIADA).stream()
                .map(CamionEnRutaDTO::resumenDeRuta)
                .toList();
    }

    private List<CamionEnRutaDTO> armarTracking(List<Entrega> mias) {
        if (mias.isEmpty()) {
            return List.of();
        }
        Set<ObjectId> idsMias = mias.stream().map(Entrega::getId).collect(Collectors.toSet());

        List<CamionEnRutaDTO> resultado = new ArrayList<>();
        for (Ruta ruta : rutaRepository.findIniciadasConEntregas(mias)) {
            for (Entrega entrega : ruta.getEntregas()) {
                if (idsMias.contains(entrega.getId())) {
                    resultado.add(new CamionEnRutaDTO(ruta, entrega));
                }
            }
        }
        return resultado;
    }

    @Override
    public Ruta asignarChofer(ObjectId id, String choferId, String choferNombre) {
        Ruta ruta = obtenerPorId(id);
        ruta.asignarChofer(choferId, choferNombre);
        return rutaRepository.save(ruta);
    }

    @Override
    public List<Ruta> obtenerDelChofer(String choferId) {
        java.time.LocalDate hoy = java.time.LocalDate.now(java.time.ZoneId.of("America/Argentina/Buenos_Aires"));
        return rutaRepository.findByChoferId(choferId).stream()
                .filter(r -> r.getEstado() != EstadoRuta.FINALIZADA || hoy.equals(r.getFecha()))
                .sorted(java.util.Comparator.comparing((Ruta r) -> r.getEstado() != EstadoRuta.INICIADA)
                        .thenComparing(Ruta::getFecha, java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())))
                .toList();
    }

    @Override
    public List<CamionEnRutaDTO> obtenerActivasDelChofer(String choferId) {
        return rutaRepository.findByChoferId(choferId).stream()
                .filter(r -> r.getEstado() == EstadoRuta.INICIADA)
                .map(CamionEnRutaDTO::resumenDeRuta)
                .toList();
    }
}
