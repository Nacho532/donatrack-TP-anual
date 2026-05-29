package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
public class Donacion {
    private Long id;
    private double cantidadTotal;
    private UnidadMedida unidad;
    private Subcategoria subcategoria;
    private LocalDate fechaVencimiento;
    private Boolean esNuevo;
    private EstadoDonacion estado;
    private List<Bien> bienesAsociados = new ArrayList<>();

    // AGREGA ESTA LÍNEA QUE FALTABA:
    private PersonaDonante donante;

    public Donacion() {
        this.estado = EstadoDonacion.EN_DEPOSITO;
        this.cantidadTotal = 0.0;
    }

    public void agregarBien(Bien bien) {
        this.bienesAsociados.add(bien);
        this.cantidadTotal += bien.getCantidad();
    }
}