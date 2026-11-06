package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.logistica.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.DonacionesServiceClient;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.LogisticaEventPublisher;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.DonacionPendienteRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EntregaServiceImpl implements EntregaService {

    private final EntregaRepository entregaRepository;
    private final LogisticaEventPublisher eventPublisher;
    private final DonacionPendienteRepository donacionPendienteRepository;

    public EntregaServiceImpl(EntregaRepository entregaRepository, LogisticaEventPublisher eventPublisher, DonacionPendienteRepository donacionPendienteRepository) {
        this.entregaRepository = entregaRepository;
        this.eventPublisher = eventPublisher;
        this.donacionPendienteRepository = donacionPendienteRepository;
    }

    @Override
    public Entrega obtenerPorId(ObjectId entregaId) {
        return entregaRepository.findById(entregaId)
                .orElseThrow(() -> new IllegalArgumentException("La entrega con ID " + entregaId + " no existe."));

    }


    @Override
    public Entrega confirmarRecepcion(ObjectId entregaId, List<Foto> fotos, String usuarioResponsable) { // Cambiado a ObjectId
        Entrega entrega = entregaRepository.findById(entregaId)
                .orElseThrow(() -> new IllegalArgumentException("La entrega no existe."));
        entrega.confirmarRecepcion(fotos, usuarioResponsable);
        entregaRepository.save(entrega);

        eventPublisher.publicarEntregaExitosa(new EntregaExitosaEvent(
                entrega.getDonacion().getDonacionId(),
                entrega.getEntidadBeneficiariaId(),
                entrega.getDonanteId(),
                entrega.getPatenteCamion(),
                entrega.getFechaEntrega().toString()
        ));
        return entrega;
    }
    @Override
    public Entrega registrarNoRecibida(ObjectId entregaId, String motivo, String usuarioResponsable) {
        Entrega entrega = entregaRepository.findById(entregaId)
                .orElseThrow(() -> new IllegalArgumentException("La entrega no existe."));

        entrega.registrarNoRecibida(motivo, usuarioResponsable);
        entregaRepository.save(entrega);

        DonacionAEntregar donacion = entrega.getDonacion();
        donacion.registrarEntregaNoRecibida(motivo);
        donacionPendienteRepository.guardar(donacion);

        eventPublisher.publicarEntregaFallida(new EntregaFallidaEvent(
                entrega.getDonacion().getDonacionId(),
                entrega.getEntidadBeneficiariaId(),
                entrega.getDonanteId(),
                motivo
        ));

        return entrega;
    }

    @Override
    public List<Entrega> obtenerPorEntidad(Long entidadId, EstadoEntrega estado) {
        return entregaRepository.findByEntidad(entidadId, estado);
    }

    @Override
    public List<Entrega> obtenerPorDonacion(Long donacionId) {
        return entregaRepository.findByDonacion(donacionId);
    }

    @Override
    public List<Entrega> obtenerFiltradas(EstadoEntrega estado, Boolean conFotos, LocalDateTime desde, Integer limite) {
        return entregaRepository.findFiltradas(estado, conFotos, desde, limite);
    }

    private record RutaConEntrega(Ruta ruta, Entrega entrega) {}
}
