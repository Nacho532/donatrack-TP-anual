package ar.edu.utn.frba.ddsi.donaciones.models.entities.utils;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CambioEstado {
    private Long id;
    private EstadoDonacion estadoAnterior;
    private EstadoDonacion estadoNuevo;
    private LocalDateTime fecha;
    private String motivo;
    private String usuarioResponsable;

    public CambioEstado(EstadoDonacion estadoAnterior, EstadoDonacion estadoNuevo, String motivo, String usuarioResponsable) {
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.fecha = LocalDateTime.now();
        this.motivo = motivo;
        this.usuarioResponsable = usuarioResponsable;
    }
}
