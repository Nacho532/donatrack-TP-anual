package ar.edu.utn.frba.ddsi.logistica.infrastructure;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;

import java.util.List;

public interface PlanificadorRutasClient {
    void solicitarPlanificacion(String requestId, List<DonacionAEntregar> donaciones, List<Camion> camionesDisponibles);
}
