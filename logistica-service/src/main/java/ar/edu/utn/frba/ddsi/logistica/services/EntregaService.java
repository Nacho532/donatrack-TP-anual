package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Foto;

import java.util.List;

public interface EntregaService {
    Entrega obtenerPorId(Long entregaId);
    Entrega confirmarRecepcion(Long entregaId, List<Foto> fotos, String usuarioResponsable);
    Entrega registrarNoRecibida(Long entregaId, String motivo, String usuarioResponsable);
}
