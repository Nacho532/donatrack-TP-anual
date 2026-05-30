package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacionesIndependientes;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class DonacionesIndependientes {

    private Long id;
    private PersonaDonante personaDonante;
    private String descripcionGeneral;
    private LocalDateTime fechaRegistro;
    private List<Bien> bienes;
    private List<DonacionIndependiente> donaciones;

    public DonacionesIndependientes() {
        this.bienes = new ArrayList<>();
        this.donaciones = new ArrayList<>();
    }


    public void agregarDonacion(DonacionIndependiente donacionIndependiente) {
        if (donacionIndependiente != null) {
            this.donaciones.add(donacionIndependiente);
        }
    }

    public void agregarBien(Bien bien) {
        if (bien != null) {
            this.bienes.add(bien);
        }
    }


    public Cantidad obtenerTotal() {
        if (donaciones.isEmpty()) {
            return null;
        }
        return null;
        //return donaciones.getFirst().getCantidad();
    }

    public int obtenerConteo() {
        return donaciones.size();
    }
}