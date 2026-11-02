package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.actividad.DonacionRegistrada;
import ar.edu.utn.frba.ddsi.incentivos.models.actividad.EntregaRecibida;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CondicionMisionTest {

    private static final LocalDate HOY = LocalDate.of(2026, 6, 15);
    private long ids = 1;

    private DonacionRegistrada donacion(String fecha, String categoria, int bienes) {
        return new DonacionRegistrada(ids++, 7L, categoria, null, bienes, LocalDate.parse(fecha).atTime(10, 0));
    }

    private static ActividadDonante donaciones(DonacionRegistrada... donaciones) {
        return new ActividadDonante(List.of(donaciones), List.of());
    }

    // ------------------------------------------------------------------ Racha

    @Test
    void laRachaCuentaMesesConsecutivosHastaElMesActual() {
        RachaMision racha = new RachaMision(3);
        ActividadDonante actividad = donaciones(
                donacion("2026-04-02", "Alimentos", 1),
                donacion("2026-05-20", "Alimentos", 1),
                donacion("2026-05-21", "Alimentos", 1),
                donacion("2026-06-01", "Alimentos", 1));

        assertThat(racha.progreso(actividad, HOY)).isEqualTo(3);
        assertThat(racha.seCumple(3)).isTrue();
    }

    @Test
    void siEsteMesTodaviaNoDonoLaRachaSigueDesdeElMesAnterior() {
        RachaMision racha = new RachaMision(3);
        ActividadDonante actividad = donaciones(
                donacion("2026-04-02", "Alimentos", 1),
                donacion("2026-05-20", "Alimentos", 1));

        assertThat(racha.progreso(actividad, HOY)).isEqualTo(2);
        assertThat(racha.perdioProgreso(actividad, HOY)).isFalse();
    }

    @Test
    void unMesCompletoSinDonarCortaLaRacha() {
        RachaMision racha = new RachaMision(3);
        ActividadDonante actividad = donaciones(
                donacion("2026-02-10", "Alimentos", 1),
                donacion("2026-03-10", "Alimentos", 1),
                donacion("2026-04-10", "Alimentos", 1));

        assertThat(racha.progreso(actividad, HOY)).isZero();
        assertThat(racha.perdioProgreso(actividad, HOY)).isTrue();
    }

    @Test
    void unHuecoEnElMedioReiniciaElConteo() {
        RachaMision racha = new RachaMision(3);
        ActividadDonante actividad = donaciones(
                donacion("2026-02-10", "Alimentos", 1),
                donacion("2026-03-10", "Alimentos", 1),
                donacion("2026-05-10", "Alimentos", 1),
                donacion("2026-06-10", "Alimentos", 1));

        assertThat(racha.progreso(actividad, HOY)).isEqualTo(2);
    }

    @Test
    void laRachaAtraviesaElCambioDeAnio() {
        RachaMision racha = new RachaMision(3);
        ActividadDonante actividad = donaciones(
                donacion("2025-12-10", "Alimentos", 1),
                donacion("2026-01-10", "Alimentos", 1),
                donacion("2026-02-10", "Alimentos", 1));

        assertThat(racha.progreso(actividad, LocalDate.of(2026, 2, 20))).isEqualTo(3);
    }

    @Test
    void sinDonacionesNoHayRachaNiPerdida() {
        RachaMision racha = new RachaMision(3);

        assertThat(racha.progreso(ActividadDonante.vacia(), HOY)).isZero();
        assertThat(racha.perdioProgreso(ActividadDonante.vacia(), HOY)).isFalse();
    }

    // ------------------------------------------------------------------ Completitud

    @Test
    void laCompletitudCuentaCategoriasDistintasSinImportarMayusculas() {
        CompletitudMision completitud = new CompletitudMision(3);
        ActividadDonante actividad = donaciones(
                donacion("2026-06-01", "Alimentos", 1),
                donacion("2026-06-02", "alimentos ", 1),
                donacion("2026-06-03", "Vestimenta", 1));

        assertThat(completitud.progreso(actividad, HOY)).isEqualTo(2);
        assertThat(completitud.seCumple(2)).isFalse();
    }

    // ------------------------------------------------------------------ Hábil Donador

    @Test
    void elHabilDonadorMiraLaDonacionMasGrandeNoLaSuma() {
        HabilDonadorMision habil = new HabilDonadorMision(5);
        ActividadDonante actividad = donaciones(
                donacion("2026-06-01", "Alimentos", 3),
                donacion("2026-06-02", "Alimentos", 4));

        assertThat(habil.progreso(actividad, HOY)).isEqualTo(4);
        assertThat(habil.seCumple(habil.progreso(actividad, HOY))).isFalse();
    }

    @Test
    void elHabilDonadorSeCumpleConUnaDonacionQueAlcanzaElObjetivo() {
        HabilDonadorMision habil = new HabilDonadorMision(5);

        assertThat(habil.seCumple(habil.progreso(donaciones(donacion("2026-06-01", "Alimentos", 5)), HOY))).isTrue();
    }

    // ------------------------------------------------------------------ Donaciones Exitosas

    @Test
    void lasDonacionesExitosasCuentanEntregasRecibidas() {
        DonacionesExitosasMision exitosas = new DonacionesExitosasMision(2);
        LocalDateTime ahora = HOY.atStartOfDay();
        ActividadDonante actividad = new ActividadDonante(List.of(), List.of(
                new EntregaRecibida(1L, 7L, 100L, ahora),
                new EntregaRecibida(2L, 7L, 101L, ahora)));

        assertThat(exitosas.progreso(actividad, HOY)).isEqualTo(2);
        assertThat(exitosas.seCumple(2)).isTrue();
    }

    @Test
    void elObjetivoTieneQueSerPositivo() {
        assertThatThrownBy(() -> new RachaMision(0)).isInstanceOf(IllegalArgumentException.class);
    }
}
