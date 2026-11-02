package ar.edu.utn.frba.ddsi.incentivos.models.donantes;

import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Insignia que gana el donante al completar una misión. Cada insignia es una misión cumplida, así que
 * el ranking mensual cuenta insignias obtenidas en el mes.
 *
 * <p>Nace oculta: el TP dice que se ve en el perfil "en caso de que las configure como visibles".</p>
 */
@Entity
@Table(name = "insignia", indexes = @Index(name = "idx_insignia_obtenida", columnList = "obtenida_en"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Insignia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donante_id", nullable = false)
    private Donante donante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mision_id", nullable = false)
    private Mision mision;

    @Column(name = "obtenida_en", nullable = false)
    private LocalDateTime obtenidaEn;

    @Column(nullable = false)
    private boolean visible;

    Insignia(Donante donante, Mision mision, LocalDateTime obtenidaEn) {
        this.donante = donante;
        this.mision = mision;
        this.obtenidaEn = obtenidaEn;
        this.visible = false;
    }

    public void cambiarVisibilidad(boolean visible) {
        this.visible = visible;
    }
}
