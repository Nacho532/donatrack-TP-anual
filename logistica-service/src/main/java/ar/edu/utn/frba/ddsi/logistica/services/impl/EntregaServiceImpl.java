package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.logistica.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.DonacionesServiceClient;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.LogisticaEventPublisher;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntregaServiceImpl implements EntregaService {

    private final RutaRepository rutaRepository;
    private final DonacionesServiceClient donacionesServiceClient;
    private final LogisticaEventPublisher eventPublisher;


    public EntregaServiceImpl(RutaRepository rutaRepository, DonacionesServiceClient donacionesServiceClient, LogisticaEventPublisher eventPublisher) {
        this.rutaRepository = rutaRepository;
        this.donacionesServiceClient = donacionesServiceClient;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Entrega obtenerPorId(Long entregaId) {
        return buscarRutaYEntrega(entregaId).entrega();
    }

    @Override
    public Entrega confirmarRecepcion(Long entregaId, List<Foto> fotos, String usuarioResponsable) {
        RutaConEntrega rutaConEntrega = buscarRutaYEntrega(entregaId);
        Entrega entrega = rutaConEntrega.entrega();
        entrega.confirmarRecepcion(fotos,usuarioResponsable);
        rutaRepository.save(rutaConEntrega.ruta());
        donacionesServiceClient.marcarEntregada(
                entrega.getDonacionId(),
                rutaConEntrega.ruta().getCamion().getPatente(),
                entrega.getFechaEntrega()
        );
        eventPublisher.publicarEntregaExitosa(new EntregaExitosaEvent(
                entrega.getDonacionId(),
                entrega.getEntidadBeneficiariaId(),
                entrega.getDonanteId(),
                rutaConEntrega.ruta().getCamion().getPatente(),
                entrega.getFechaEntrega().toString()
        ));
        return rutaConEntrega.entrega();
    }

    @Override
    public Entrega registrarNoRecibida(Long entregaId, String motivo, String usuarioResponsable) {
        RutaConEntrega rutaConEntrega = buscarRutaYEntrega(entregaId);
        Entrega entrega = rutaConEntrega.entrega();
        entrega.registrarNoRecibida(motivo, usuarioResponsable);
        rutaRepository.save(rutaConEntrega.ruta());
        donacionesServiceClient.marcarEntregaFallida(rutaConEntrega.entrega().getDonacionId(), motivo);

        eventPublisher.publicarEntregaFallida(new EntregaFallidaEvent(
                entrega.getDonacionId(),
                entrega.getEntidadBeneficiariaId(),
                entrega.getDonanteId(),
                motivo
        ));

        return rutaConEntrega.entrega();
    }

    private RutaConEntrega buscarRutaYEntrega(Long entregaId) {
        for (Ruta ruta : rutaRepository.findAll()) {
            for (Entrega entrega : ruta.getEntregas()) {
                if (entrega.getId().equals(entregaId)) {
                    return new RutaConEntrega(ruta, entrega);
                }
            }
        }
        throw new IllegalArgumentException("La entrega con ID " + entregaId + " no existe.");
    }

    private record RutaConEntrega(Ruta ruta, Entrega entrega) {}
}
