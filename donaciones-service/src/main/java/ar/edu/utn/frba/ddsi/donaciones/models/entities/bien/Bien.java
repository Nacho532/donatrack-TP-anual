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
    private Categoria categoria;
    private EstadoBien estado;
    private LocalDate fechaVencimiento;
    private List<Foto> fotos;

    public Bien(String descripcion, Cantidad cantidad, Subcategoria subcategoria,
                Categoria categoria, LocalDate fechaVencimiento, EstadoBien estado) {
        if (categoria.isEsPerecedero() && fechaVencimiento == null) {
            throw new IllegalArgumentException("Los bienes perecederos requieren fecha de vencimiento.");
        }

        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.subcategoria = subcategoria;
        this.categoria = categoria;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado;
        this.fotos = new ArrayList<>();
    }

    public void agregarFoto(Foto foto) {
        this.fotos.add(foto);
    }

    public boolean estaVencido() {
        return this.fechaVencimiento != null &&
                this.fechaVencimiento.isBefore(LocalDate.now());
    }

    public boolean esPerecedero() {
        return this.categoria.isEsPerecedero();
    }

    public boolean requiereEstado() {
        return this.categoria.isRequiereEstado();
    }
}

