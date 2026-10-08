package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.logistica.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.DonacionesServiceClient;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.LogisticaEventPublisher;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.DonacionPendienteRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntregaServiceImpl implements EntregaService {

    private final RutaRepository rutaRepository;
    private final LogisticaEventPublisher eventPublisher;
    private final DonacionPendienteRepository donacionPendienteRepository;

    public EntregaServiceImpl(RutaRepository rutaRepository, LogisticaEventPublisher eventPublisher, DonacionPendienteRepository donacionPendienteRepository) {
        this.rutaRepository = rutaRepository;
        this.eventPublisher = eventPublisher;
        this.donacionPendienteRepository = donacionPendienteRepository;
    }

    @Override
    public Entrega obtenerPorId(ObjectId entregaId) { // Cambiado a ObjectId
        return buscarRutaYEntrega(entregaId).entrega();
    }
    @Override
    public Entrega confirmarRecepcion(ObjectId entregaId, List<Foto> fotos, String usuarioResponsable) { // Cambiado a ObjectId
        RutaConEntrega rutaConEntrega = buscarRutaYEntrega(entregaId);
        Entrega entrega = rutaConEntrega.entrega();
        entrega.confirmarRecepcion(fotos, usuarioResponsable);
        rutaRepository.save(rutaConEntrega.ruta());

        eventPublisher.publicarEntregaExitosa(new EntregaExitosaEvent(
                entrega.getDonacion().getDonacionId(),
                entrega.getEntidadBeneficiariaId(),
                entrega.getDonanteId(),
                rutaConEntrega.ruta().getCamion().getPatente(),
                entrega.getFechaEntrega().toString()
        ));
        return rutaConEntrega.entrega();
    }
    @Override
    public Entrega registrarNoRecibida(ObjectId entregaId, String motivo, String usuarioResponsable) {
        RutaConEntrega rutaConEntrega = buscarRutaYEntrega(entregaId);
        Entrega entrega = rutaConEntrega.entrega();

        entrega.registrarNoRecibida(motivo, usuarioResponsable);
        rutaRepository.save(rutaConEntrega.ruta());

        DonacionAEntregar donacion = entrega.getDonacion();
        donacion.registrarFallo(motivo);
        donacionPendienteRepository.guardar(donacion);

        eventPublisher.publicarEntregaFallida(new EntregaFallidaEvent(
                entrega.getDonacion().getDonacionId(),
                entrega.getEntidadBeneficiariaId(),
                entrega.getDonanteId(),
                motivo
        ));

        return entrega;
    }

    private RutaConEntrega buscarRutaYEntrega(ObjectId entregaId) {
        Ruta ruta = rutaRepository.findByEntregaId(entregaId)
                .orElseThrow(() -> new IllegalArgumentException("La entrega con ID " + entregaId + " no existe."));

        Entrega entrega = ruta.getEntregas().stream()
                .filter(e -> e.getId().equals(entregaId))
                .findFirst()
                .orElseThrow(); // Ya sabemos que está adentro

        return new RutaConEntrega(ruta, entrega);
    }

    private record RutaConEntrega(Ruta ruta, Entrega entrega) {}
}
