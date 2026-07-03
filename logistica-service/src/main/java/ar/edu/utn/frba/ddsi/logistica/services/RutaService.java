package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.SeguimientoRutaResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;

import java.util.List;

public interface RutaService {
    List<Ruta> obtenerTodas();
    Ruta obtenerPorId(Long id);
    Ruta iniciarRecorrido(Long id, String chofer);
    SeguimientoRutaResponse obtenerSeguimiento(Long id);
}
