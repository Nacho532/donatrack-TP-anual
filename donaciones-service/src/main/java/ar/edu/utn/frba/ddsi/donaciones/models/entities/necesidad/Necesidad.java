package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.EstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class Necesidad {
    private Long id;
    private EntidadBeneficiaria entidad;
    private Subcategoria subcategoria;
    private String descripcion;
    private Cantidad cantidadRequerida;
    private TipoNecesidad tipo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaVencimiento;
    private EstadoNecesidad estado;

    public Necesidad(Long id, EntidadBeneficiaria entidad, Subcategoria subcategoria, String descripcion, Cantidad cantidadRequerida, TipoNecesidad tipo, LocalDateTime fechaCreacion, LocalDateTime fechaVencimiento, EstadoNecesidad estado) {
        this.id = id;
        this.entidad = entidad;
        this.subcategoria = subcategoria;
        this.descripcion = descripcion;
        this.cantidadRequerida = cantidadRequerida;
        this.tipo = tipo;
        this.fechaCreacion = fechaCreacion;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado;
    }
}
