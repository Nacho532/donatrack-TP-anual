package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.LogisticaDonacionRequest;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.DonacionesServiceClient;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
import ar.edu.utn.frba.ddsi.logistica.repositories.DonacionPendienteRepository;
import ar.edu.utn.frba.ddsi.logistica.services.DonacionPendienteService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonacionPendienteServiceImpl implements DonacionPendienteService {

    private final DonacionPendienteRepository donacionPendienteRepository;
    private final DonacionesServiceClient donacionesServiceClient;

    public DonacionPendienteServiceImpl(DonacionPendienteRepository donacionPendienteRepository,
                                        DonacionesServiceClient donacionesServiceClient) {
        this.donacionPendienteRepository = donacionPendienteRepository;
        this.donacionesServiceClient = donacionesServiceClient;
    }

    /**
     * Solo para las que el planificador no pudo asignar: en donaciones siguen ASIGNADA, así que vuelven a la próxima
     * planificación sin cambiar nada allá. Una entrega no recibida no se replanifica desde acá: según el diagrama
     * de estados la donación vuelve al depósito y se asigna de nuevo por el circuito normal.
     */
    @Override
    public DonacionAEntregar replanificar(Long donacionId, String usuarioResponsable) {
        DonacionAEntregar donacion = enRevision(donacionId);
        if (donacion.isEntregaNoRecibida()) {
            throw new IllegalStateException("La entrega de la donación " + donacionId
                    + " no fue recibida: registrá que volvió al depósito para que se asigne de nuevo.");
        }
        donacion.volverAPlanificar();
        return donacionPendienteRepository.guardar(donacion);
    }

    /**
     * Primero cambia el estado en donaciones (de ENTREGA_FALLIDA a EN_DEPOSITO): si donaciones lo rechaza, logística
     * no cambia nada. Después deja de estar pendiente de entrega; si se la vuelve a asignar, llega como una nueva.
     */
    @Override
    public void devolverAlDeposito(Long donacionId, String motivo, String usuarioResponsable) {
        DonacionAEntregar donacion = enRevision(donacionId);
        if (!donacion.isEntregaNoRecibida()) {
            throw new IllegalStateException("La donación " + donacionId + " nunca salió del depósito: solo se puede volver a planificar.");
        }
        donacionesServiceClient.devolverAlDeposito(donacionId, motivo, usuarioResponsable);
        donacionPendienteRepository.eliminar(donacionId);
    }

    private DonacionAEntregar enRevision(Long donacionId) {
        DonacionAEntregar donacion = donacionPendienteRepository.findByDonacionId(donacionId)
                .orElseThrow(() -> new IllegalArgumentException("No hay una entrega pendiente de la donación " + donacionId + "."));
        if (!donacion.isRequiereRevisionManual()) {
            throw new IllegalStateException("La donación " + donacionId + " no está en revisión.");
        }
        return donacion;
    }

    @Override
    public void recibirDonacionAsignada(LogisticaDonacionRequest request) {
        DonacionAEntregar donacionAEntregar = new DonacionAEntregar(
                request.donacionId(),
                request.entidadBeneficiariaId(),
                request.donanteId(),
                request.direccionEntrega(),
                request.subcategoria(),
                request.cantidad(),
                request.volumenM3()
        );
        // Sin esto el planificador recibía las coordenadas del depósito para todas las paradas (F08)
        donacionAEntregar.setLatitud(request.latitud());
        donacionAEntregar.setLongitud(request.longitud());
        donacionPendienteRepository.guardar(donacionAEntregar);
    }

    @Override
    public List<DonacionAEntregar> obtenerPendientes() {
        return donacionPendienteRepository.obtenerTodas();
    }

    @Override
    public List<DonacionAEntregar> obtenerPorRevisionManual(boolean requiereRevisionManual) {
        return donacionPendienteRepository.findByRequiereRevisionManual(requiereRevisionManual);
    }

    @Override
    public List<DonacionAEntregar> obtenerPendientesDeEntidad(Long entidadId) {
        return donacionPendienteRepository.findByEntidad(entidadId);
    }
}
