package ar.edu.utn.frba.ddsi.incentivos.models.donantes;

import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "insignia")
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
