package ar.edu.utn.frba.ddsi.donaciones.models.entities.estadoDonacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class HistorialDonacion {
    private Long id;
    private EstadoDonacion estadoAnterior;
    private EstadoDonacion estadoNuevo;
    private LocalDateTime fecha;
    private String motivo;
    private String usuarioResponsable;

    public HistorialDonacion(EstadoDonacion estadoAnterior, EstadoDonacion estadoNuevo, String motivo, String usuarioResponsable) {
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.fecha = LocalDateTime.now();
        this.motivo = motivo;
        this.usuarioResponsable = usuarioResponsable;
    }
}

