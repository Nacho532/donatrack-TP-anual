package ar.edu.utn.frba.ddsi.incentivos.models.donantes;

import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.CompletitudMision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.HabilDonadorMision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DonanteTest {

    private final Mision habil = new Mision("Hábil Donador", new HabilDonadorMision(5));
    private final Mision completitud = new Mision("Completitud", new CompletitudMision(2));
    private final Categoria colaborador = new Categoria(1, "Colaborador", List.of(habil, completitud));
    private final Categoria sostenedor = new Categoria(2, "Sostenedor", List.of(new Mision("Otra", new HabilDonadorMision(10))));
    private final LocalDateTime ahora = LocalDateTime.of(2026, 6, 15, 10, 0);

    @Test
    void empiezaEnLaPrimeraMisionDeSuCategoria() {
        Donante donante = Donante.nuevo(1L, "Ana", colaborador);

        assertThat(donante.misionActual()).contains(habil);
        assertThat(donante.getInicioMisionActual()).isNull();
    }

    @Test
    void completarUnaMisionDaLaInsigniaOcultaYDesbloqueaLaSiguiente() {
        Donante donante = Donante.nuevo(1L, "Ana", colaborador);

        Insignia insignia = donante.completarMisionActual(ahora);

        assertThat(insignia.getMision()).isEqualTo(habil);
        assertThat(insignia.isVisible()).isFalse();
        assertThat(donante.misionActual()).contains(completitud);
        assertThat(donante.getInicioMisionActual()).isEqualTo(ahora);
    }

    @Test
    void alCompletarLaUltimaMisionNoQuedaMisionEnCursoNiFalla() {
        Donante donante = Donante.nuevo(1L, "Ana", colaborador);
        donante.completarMisionActual(ahora);
        donante.completarMisionActual(ahora.plusDays(1));

        assertThat(donante.completoSuCategoria()).isTrue();
        assertThat(donante.misionActual()).isEmpty();
        assertThatThrownBy(() -> donante.completarMisionActual(ahora.plusDays(2)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void subirDeCategoriaReiniciaLasMisiones() {
        Donante donante = Donante.nuevo(1L, "Ana", colaborador);
        donante.completarMisionActual(ahora);
        donante.completarMisionActual(ahora);

        donante.subirA(sostenedor, ahora);

        assertThat(donante.getCategoria()).isEqualTo(sostenedor);
        assertThat(donante.getMisionesCompletadasEnCategoria()).isZero();
        assertThat(donante.getInsignias()).hasSize(2);
    }

    @Test
    void sinNombreSeMuestraElId() {
        assertThat(Donante.nuevo(9L, null, colaborador).nombreParaMostrar()).isEqualTo("Donante 9");
    }
}
