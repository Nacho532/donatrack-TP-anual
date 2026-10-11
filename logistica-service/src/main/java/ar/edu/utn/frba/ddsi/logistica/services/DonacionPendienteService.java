package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.LogisticaDonacionRequest;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;

import java.util.List;

public interface DonacionPendienteService {
    void recibirDonacionAsignada(LogisticaDonacionRequest request);
    List<DonacionAEntregar> obtenerPendientes();
    List<DonacionAEntregar> obtenerPorRevisionManual(boolean requiereRevisionManual);
    List<DonacionAEntregar> obtenerPendientesDeEntidad(Long entidadId);
}
