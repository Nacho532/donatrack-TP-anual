package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Bien {
    private Long id;
    private String descripcion;
    private Cantidad cantidad;
    private Subcategoria subcategoria;
    private EstadoBien estado;
    private LocalDate fechaVencimiento;
    private List<Foto> fotos;

    public Bien(String descripcion, Cantidad cantidad, Subcategoria subcategoria) {
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.subcategoria = subcategoria;
        this.fotos = new ArrayList<Foto>();
    }

    public void agregarFoto(Foto foto) {
        this.fotos.add(foto);
    }

    public void agregarCantidad(Cantidad cantidad) {}

    public boolean estaVencido() {
        return this.fechaVencimiento != null && this.fechaVencimiento.isBefore(LocalDate.now());
    }

    public boolean requiereEstado() {
        //TODO
        return true;
    }
}
