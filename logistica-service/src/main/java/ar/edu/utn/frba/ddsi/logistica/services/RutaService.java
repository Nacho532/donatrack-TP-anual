package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;

import java.util.List;

public interface RutaService {
    List<Ruta> obtenerTodas();
    Ruta obtenerPorId(Long id);
    Ruta iniciarRecorrido(Long id, String chofer);
}
