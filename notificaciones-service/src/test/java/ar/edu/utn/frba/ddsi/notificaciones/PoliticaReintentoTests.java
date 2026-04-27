package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.PoliticaDeReintento.PoliticaReintento;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class PoliticaReintentoTests {
  @Test
  void permiteReintento_conIntentosDisponibles_retornaTrue() {
    PoliticaReintento politica = new PoliticaReintento(3, Duration.ofMinutes(5));

    assertTrue(politica.permiteReintento(0));
    assertTrue(politica.permiteReintento(1));
    assertTrue(politica.permiteReintento(2));
  }

  @Test
  void permiteReintento_sinIntentosDisponibles_retornaFalse() {
    PoliticaReintento politica = new PoliticaReintento(3, Duration.ofMinutes(5));

    assertFalse(politica.permiteReintento(3));
    assertFalse(politica.permiteReintento(5));
  }

  @Test
  void permiteReintento_conMaxIntentosEnCero_nuncaPermite() {
    PoliticaReintento politica = new PoliticaReintento(0, Duration.ofMinutes(5));

    assertFalse(politica.permiteReintento(0));
  }
}
