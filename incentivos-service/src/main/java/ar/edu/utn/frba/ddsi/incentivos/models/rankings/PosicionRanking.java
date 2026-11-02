package ar.edu.utn.frba.ddsi.incentivos.models.rankings;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Un renglón del ranking mensual. Guarda el nombre que tenía el donante al cerrar el mes: el ranking
 * es una foto del mes y no cambia si después el donante cambia su nombre.
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PosicionRanking {

    @Column(nullable = false)
    private int posicion;

    @Column(name = "donante_id", nullable = false)
    private Long donanteId;

    private String nombre;

    @Column(name = "misiones_cumplidas", nullable = false)
    private int misionesCumplidas;

    public PosicionRanking(int posicion, Long donanteId, String nombre, int misionesCumplidas) {
        this.posicion = posicion;
        this.donanteId = donanteId;
        this.nombre = nombre;
        this.misionesCumplidas = misionesCumplidas;
    }
}
