package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacionesIndependientes;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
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
    private List<Donacion> donaciones;

    public DonacionesIndependientes() {
        this.donaciones = new ArrayList<>();
    }

    public void agregarDonacion(Donacion donacion) {
        if (donacion != null) {
            this.donaciones.add(donacion);
        }
    }

    public Cantidad obtenerTotal() {
        if (donaciones.isEmpty()) {
            return null;
        }
        return donaciones.getFirst().getCantidad();
    }

    public int obtenerConteo() {
        return donaciones.size();
    }
}