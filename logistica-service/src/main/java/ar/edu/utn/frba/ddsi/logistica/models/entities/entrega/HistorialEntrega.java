package ar.edu.utn.frba.ddsi.logistica.models.entities.entrega;

import dev.morphia.annotations.Entity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter @Setter
public class HistorialEntrega {

    private EstadoEntrega estadoAnterior;
    private EstadoEntrega estadoNuevo;
    private LocalDateTime fecha;
    private String motivo;
    private String usuarioResponsable;

    public HistorialEntrega() {}

    public HistorialEntrega(EstadoEntrega estadoAnterior, EstadoEntrega estadoNuevo, String motivo, String usuarioResponsable) {
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.fecha = LocalDateTime.now();
        this.motivo = motivo;
        this.usuarioResponsable = usuarioResponsable;
    }
}
