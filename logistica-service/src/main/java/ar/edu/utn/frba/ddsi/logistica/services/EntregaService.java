package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Foto;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;
import java.util.List;

public interface EntregaService {
    Entrega obtenerPorId(ObjectId entregaId);
    Entrega confirmarRecepcion(ObjectId entregaId, List<Foto> fotos, String usuarioResponsable);
    Entrega registrarNoRecibida(ObjectId entregaId, String motivo, String usuarioResponsable);
    List<Entrega> obtenerPorEntidad(Long entidadId, EstadoEntrega estado);

    List<Entrega> obtenerPorDonacion(Long donacionId);
    List<Entrega> obtenerFiltradas(EstadoEntrega estado, Boolean conFotos, LocalDateTime desde, Integer limite);
}
