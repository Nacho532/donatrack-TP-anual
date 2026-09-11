package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Donacion {
    private Long id;
    private Subcategoria subcategoria;
    private Cantidad cantidad;  // Contiene: valor + unidad
    private EstadoDonacion estado;
    private LocalDateTime fechaRegistro;
    private LocalDate fechaVencimiento;
    private String descripcion;
    
    public void cambiarEstado(EstadoDonacion nuevoEstado, String motivo) {
        // Implementar cambio de estado
    }

    public String getUnidad() {
        return cantidad != null ? cantidad.getUnidad().toString() : null;
    }

    public boolean estaVencida() {
        return fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now());
    }
}