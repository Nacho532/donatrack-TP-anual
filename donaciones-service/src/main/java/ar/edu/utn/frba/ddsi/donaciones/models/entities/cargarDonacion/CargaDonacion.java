package ar.edu.utn.frba.ddsi.donaciones.models.entities.cargarDonacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
@Entity
@Table(name = "carga_donacion")
public class CargaDonacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro;

    @ManyToOne
    @JoinColumn(name = "donante_id", nullable = false)
    private PersonaDonante donante;

    // Una carga física contiene múltiples donaciones lógicas e independientes
    // (la FK carga_donacion_id vive en donacion_independiente)
    @ToString.Exclude
    @OneToMany(mappedBy = "carga")
    private List<DonacionIndependiente> donacionesSegmentadas = new ArrayList<>();

    public CargaDonacion() {
        this.fechaRegistro = LocalDate.now();
    }
}
