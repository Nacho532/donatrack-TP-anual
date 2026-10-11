package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.CamionEnRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.SeguimientoRutaResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import org.bson.types.ObjectId;

import java.util.List;

public interface RutaService {
    List<Ruta> obtenerTodas();
    Ruta obtenerPorId(ObjectId id);
    Ruta iniciarRecorrido(ObjectId id, String chofer);
    SeguimientoRutaResponse obtenerSeguimiento(ObjectId id);
    Ruta finalizarRuta(ObjectId id);
    List<Ruta> obtenerPorEstado(EstadoRuta estado);
    List<CamionEnRutaDTO> obtenerActivasDelDonante(Long donanteId);
    List<CamionEnRutaDTO> obtenerActivasDeEntidad(Long entidadId);
    List<CamionEnRutaDTO> obtenerTodasActivas();
}
