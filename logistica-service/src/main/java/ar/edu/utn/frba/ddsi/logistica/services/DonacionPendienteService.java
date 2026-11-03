package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.LogisticaDonacionRequest;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;

import java.util.List;

public interface DonacionPendienteService {
    void recibirDonacionAsignada(LogisticaDonacionRequest request);
    List<DonacionAEntregar> obtenerPendientes();
    List<DonacionAEntregar> obtenerPorRevisionManual(boolean requiereRevisionManual);
    List<DonacionAEntregar> obtenerPendientesDeEntidad(Long entidadId);

    /** Revisión de una donación que el planificador no pudo asignar: vuelve a la próxima planificación de rutas. */
    DonacionAEntregar replanificar(Long donacionId, String usuarioResponsable);

    /** Revisión de una entrega no recibida: la donación volvió al depósito y sale de logística. */
    void devolverAlDeposito(Long donacionId, String motivo, String usuarioResponsable);
}
