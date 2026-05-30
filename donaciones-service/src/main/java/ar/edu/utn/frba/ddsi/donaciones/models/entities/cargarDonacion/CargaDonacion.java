package ar.edu.utn.frba.ddsi.donaciones.models.entities.cargarDonacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
public class CargaDonacion {
    private Long id;
    private LocalDate fechaRegistro;
    private PersonaDonante donante;

    // Una carga física contiene múltiples donaciones lógicas e independientes
    private List<DonacionIndependiente> donacionesSegmentadas = new ArrayList<>();

    public CargaDonacion() {
        this.fechaRegistro = LocalDate.now();
    }
}