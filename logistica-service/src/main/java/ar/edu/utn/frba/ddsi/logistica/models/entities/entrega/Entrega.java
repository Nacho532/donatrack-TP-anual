package ar.edu.utn.frba.ddsi.logistica.models.entities.entrega;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Entrega {
    private Long id;
    private Long donacionId;
    private Long entidadBeneficiariaId;
    private Long donanteId;
    private String direccionDestino;
    private int orden;

    @Setter(AccessLevel.NONE)
    private EstadoEntrega estado;
    private LocalDateTime fechaEntrega;
    private List<Foto> fotosRecepcion;
    private String justificacionFallo;
    private List<HistorialEntrega> historial;

    public Entrega(Long donacionId, Long entidadBeneficiariaId, Long donanteId, String direccionDestino, int orden) {
        this.donacionId = donacionId;
        this.entidadBeneficiariaId = entidadBeneficiariaId;
        this.donanteId = donanteId;
        this.direccionDestino = direccionDestino;
        this.orden = orden;
        this.estado = EstadoEntrega.PENDIENTE;
        this.fotosRecepcion = new ArrayList<>();
        this.historial = new ArrayList<>();
    }

    public void marcarEnTraslado(String usuarioResponsable) {
        cambiarEstado(EstadoEntrega.EN_TRASLADO, null, usuarioResponsable);
    }

    public void confirmarRecepcion(List<Foto> fotos, String usuarioResponsable) {
        validarQueEsteEnTraslado();
        this.fotosRecepcion.addAll(fotos);
        this.fechaEntrega = LocalDateTime.now();
        cambiarEstado(EstadoEntrega.ENTREGADA, null, usuarioResponsable);
    }

    public void registrarNoRecibida(String motivo, String usuarioResponsable) {
        validarQueEsteEnTraslado();
        this.justificacionFallo = motivo;
        cambiarEstado(EstadoEntrega.NO_RECIBIDA, motivo, usuarioResponsable);
    }

    private void validarQueEsteEnTraslado() {
        if (this.estado != EstadoEntrega.EN_TRASLADO) {
            throw new IllegalStateException("La entrega " + id + " no puede confirmarse porque su estado es " + estado);
        }
    }

    private void cambiarEstado(EstadoEntrega nuevoEstado, String motivo, String usuarioResponsable) {
        EstadoEntrega estadoAnterior = this.estado;
        this.estado = nuevoEstado;
        this.historial.add(new HistorialEntrega(estadoAnterior, nuevoEstado, motivo, usuarioResponsable));
    }
}
