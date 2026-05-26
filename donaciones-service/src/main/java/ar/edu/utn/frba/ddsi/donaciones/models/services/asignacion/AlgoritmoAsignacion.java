package ar.edu.utn.frba.ddsi.donaciones.models.services.asignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import java.util.List;
import java.util.Map;

public interface AlgoritmoAsignacion {
    Map<Necesidad, Double> puntuar(Donacion donacion, List<Necesidad> necesidades);
}