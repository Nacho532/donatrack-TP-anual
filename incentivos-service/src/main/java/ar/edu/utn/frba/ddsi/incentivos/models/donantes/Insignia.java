package ar.edu.utn.frba.ddsi.incentivos.models.donantes;

import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import jakarta.persistence.*;
import lombok.Getter;

import java.util.UUID;

@Getter
public class Insignia {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "mision_id")
    private Mision mision;

    public Insignia(Mision mision) {
        this.mision = mision;
    }
}
