package ar.edu.utn.frba.ddsi.logistica.models.entities.entrega;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
public class HistorialEntrega {
    @Setter
    private Long id;
    private EstadoEntrega estadoAnterior;
    private EstadoEntrega estadoNuevo;
    private LocalDateTime fecha;
    private String motivo;
    private String usuarioResponsable;

    public HistorialEntrega(EstadoEntrega estadoAnterior, EstadoEntrega estadoNuevo, String motivo, String usuarioResponsable) {
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.fecha = LocalDateTime.now();
        this.motivo = motivo;
        this.usuarioResponsable = usuarioResponsable;
    }
}
