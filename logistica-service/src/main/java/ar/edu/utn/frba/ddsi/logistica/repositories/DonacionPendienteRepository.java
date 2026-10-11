package ar.edu.utn.frba.ddsi.logistica.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;

import java.util.List;
import java.util.Optional;

public interface DonacionPendienteRepository {
    DonacionAEntregar guardar(DonacionAEntregar donacionAEntregar);
    List<DonacionAEntregar> obtenerTodas();
    List<DonacionAEntregar> obtenerPendientesParaPlanificar();
    List<DonacionAEntregar> findByRequiereRevisionManual(boolean requiereRevisionManual);
    Optional<DonacionAEntregar> findByDonacionId(Long donacionId);
    void eliminar(Long donacionId);
    List<DonacionAEntregar> findByEntidad(Long entidadId);
}
