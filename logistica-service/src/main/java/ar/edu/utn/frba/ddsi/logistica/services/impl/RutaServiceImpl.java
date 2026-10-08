package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.SeguimientoRutaResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.eventos.InicioRutaEvent;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.DonacionesServiceClient;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.LogisticaEventPublisher;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RutaServiceImpl implements RutaService {

    private final RutaRepository rutaRepository;
    private final DonacionesServiceClient donacionesServiceClient;
    private final LogisticaEventPublisher eventPublisher;

    @Value("${logistica.seguimiento.base-url}")
    private String seguimientoBaseUrl;

    public RutaServiceImpl(RutaRepository rutaRepository, DonacionesServiceClient donacionesServiceClient, LogisticaEventPublisher eventPublisher) {
        this.rutaRepository = rutaRepository;
        this.donacionesServiceClient = donacionesServiceClient;
        this.eventPublisher = eventPublisher;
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

        String linkSeguimiento = seguimientoBaseUrl + "/" + guardada.getId().toString();

        List<Long> entidadesIds = guardada.getEntregas().stream().map(Entrega::getEntidadBeneficiariaId).toList();
        List<Long> donantesIds = guardada.getEntregas().stream().map(Entrega::getDonanteId).toList();

        for (Entrega entrega : guardada.getEntregas()) {
            donacionesServiceClient.marcarEnTraslado(entrega.getDonacion().getDonacionId(), linkSeguimiento);
        }

        eventPublisher.publicarInicioRuta(new InicioRutaEvent(
                guardada.getId().toString(),
                linkSeguimiento,
                entidadesIds,
                donantesIds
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
        return rutaRepository.save(ruta);
    }

    @Override
    public List<Ruta> obtenerPorEstado(EstadoRuta estado) {
        return rutaRepository.findByEstado(estado);
    }
}
