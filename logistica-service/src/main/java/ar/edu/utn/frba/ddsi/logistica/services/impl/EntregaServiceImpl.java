package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.infrastructure.DonacionesServiceClient;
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

    public EntregaServiceImpl(RutaRepository rutaRepository, DonacionesServiceClient donacionesServiceClient) {
        this.rutaRepository = rutaRepository;
        this.donacionesServiceClient = donacionesServiceClient;
    }

    @Override
    public Entrega obtenerPorId(Long entregaId) {
        return buscarRutaYEntrega(entregaId).entrega();
    }

    @Override
    public Entrega confirmarRecepcion(Long entregaId, List<Foto> fotos, String usuarioResponsable) {
        RutaConEntrega rutaConEntrega = buscarRutaYEntrega(entregaId);
        rutaConEntrega.entrega().confirmarRecepcion(fotos, usuarioResponsable);
        rutaRepository.save(rutaConEntrega.ruta());
        donacionesServiceClient.marcarEntregada(
                rutaConEntrega.entrega().getDonacionId(),
                rutaConEntrega.ruta().getCamion().getPatente(),
                rutaConEntrega.entrega().getFechaEntrega()
        );
        return rutaConEntrega.entrega();
    }

    @Override
    public Entrega registrarNoRecibida(Long entregaId, String motivo, String usuarioResponsable) {
        RutaConEntrega rutaConEntrega = buscarRutaYEntrega(entregaId);
        rutaConEntrega.entrega().registrarNoRecibida(motivo, usuarioResponsable);
        rutaRepository.save(rutaConEntrega.ruta());
        donacionesServiceClient.marcarEntregaFallida(rutaConEntrega.entrega().getDonacionId(), motivo);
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
