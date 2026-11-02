package ar.edu.utn.frba.ddsi.incentivos.models.rankings;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Ranking de donantes más activos de un mes, por misiones cumplidas en ese mes (sin importar la
 * categoría). Se genera al cierre del mes y queda guardado: es el historial que ve la persona
 * administradora y el que da el podio de la landing.
 */
@Entity
@Table(name = "ranking_mensual", uniqueConstraints = @UniqueConstraint(columnNames = {"anio", "mes"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RankingMensual {

    /** Cuántos se destacan en la sección visible de la aplicación. */
    public static final int DESTACADOS = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int anio;

    @Column(nullable = false)
    private int mes;

    @Column(name = "generado_en", nullable = false)
    private LocalDateTime generadoEn;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ranking_posicion", joinColumns = @JoinColumn(name = "ranking_id"))
    @OrderColumn(name = "orden")
    private List<PosicionRanking> posiciones = new ArrayList<>();

    public RankingMensual(int anio, int mes) {
        this.anio = anio;
        this.mes = mes;
    }

    /** Si se vuelve a generar el mismo mes, se reemplaza el contenido (no se duplica el mes). */
    public void actualizar(List<PosicionRanking> nuevasPosiciones, LocalDateTime cuando) {
        posiciones.clear();
        posiciones.addAll(nuevasPosiciones);
        generadoEn = cuando;
    }

    public List<PosicionRanking> destacados() {
        return posiciones.stream().limit(DESTACADOS).toList();
    }

    public Optional<PosicionRanking> posicionDe(Long donanteId) {
        return posiciones.stream().filter(p -> p.getDonanteId().equals(donanteId)).findFirst();
    }
}
