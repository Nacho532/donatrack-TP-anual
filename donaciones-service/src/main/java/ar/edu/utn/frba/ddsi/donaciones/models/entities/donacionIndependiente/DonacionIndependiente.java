package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacionIndependiente;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.estadoDonacion.HistorialDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class DonacionIndependiente {
    private Long id;
    private Subcategoria subcategoria;
    private Cantidad cantidad;
    private ar.edu.utn.frba.ddsi.donaciones.models.entities.donacionIndependiente.enums.EstadoDonacion estado;
    private LocalDateTime fechaRegistro;
    private LocalDate fechaVencimiento;
    private List<HistorialDonacion> historiaEstados;


    public DonacionIndependiente(Long id, Subcategoria subcategoria, Cantidad cantidad, LocalDate fechaVencimiento) {
        this.id = id;
        this.subcategoria = subcategoria;
        this.cantidad = cantidad;
        this.estado = ar.edu.utn.frba.ddsi.donaciones.models.entities.donacionIndependiente.enums.EstadoDonacion.EN_DEPOSITO;
        this.fechaRegistro = LocalDateTime.now();
        this.fechaVencimiento = fechaVencimiento;
        this.historiaEstados = new ArrayList<>();

        //this.historiaEstados.add(new CambioEstado(null, this.estado, "Registro inicial de donación en depósito.", "SISTEMA"));
    }

    /*
    public void cambiarEstado(EstadoDonacion nuevoEstado, String motivo) {
        CambioEstado nuevoRegistro = new CambioEstado(this.estado, nuevoEstado, motivo, "ADMINISTRADOR");
        this.historiaEstados.add(nuevoRegistro);
        this.estado = nuevoEstado;
    }

    public boolean estaVencida() {
        return this.fechaVencimiento != null &&
                this.fechaVencimiento.isBefore(LocalDate.now());
    }
    */
}
