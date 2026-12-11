package ar.edu.utn.frba.ddsi.incentivos.infrastructure.observadores;

import ar.edu.utn.frba.ddsi.incentivos.observers.RankingGenerado;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class DifusionN8nObserverTest {

    private static RankingGenerado ranking(boolean parcial) {
        return new RankingGenerado(2026, 11, parcial, List.of(
                new RankingGenerado.Puesto(1, 7L, "Ana Pérez", 4),
                new RankingGenerado.Puesto(2, 9L, "Juan Gómez", 1)));
    }

    @Test
    void elTituloNombraElMesEnCastellano() {
        assertThat(DifusionN8nObserver.tituloRanking(ranking(false))).isEqualTo("Ranking de noviembre 2026");
    }

    @Test
    void unMesQueNoTerminoSeAnunciaComoParcial() {
        assertThat(DifusionN8nObserver.tituloRanking(ranking(true))).isEqualTo("Ranking parcial de noviembre 2026");
    }

    @Test
    void cadaPuestoDiceSusMisionesConElPluralCorrecto() {
        List<RankingGenerado.Puesto> podio = ranking(false).podio();
        assertThat(DifusionN8nObserver.lineaPodio(podio.get(0))).isEqualTo("1. Ana Pérez - 4 misiones");
        assertThat(DifusionN8nObserver.lineaPodio(podio.get(1))).isEqualTo("2. Juan Gómez - 1 misión");
    }

    @Test
    void sinUrlLaDifusionEstaApagadaYNoFalla() {
        DifusionN8nObserver apagado = new DifusionN8nObserver("");
        assertThatCode(() -> apagado.rankingGenerado(ranking(false))).doesNotThrowAnyException();
    }
}
