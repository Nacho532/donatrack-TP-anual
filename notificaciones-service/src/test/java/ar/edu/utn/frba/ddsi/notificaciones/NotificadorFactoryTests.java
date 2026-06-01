package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.factory.NotificadorFactory;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class NotificadorFactoryTests {

  @Mock
  private Notificador notificadorEmail;

  @Mock
  private Notificador notificadorSMS;

  @Mock
  private Notificador notificadorWhatsapp;

  private NotificadorFactory factory;

  @BeforeEach
  void setUp() {
  }

  @Test
  void obtenerNotificador_conEmail_devuelveNotificadorEmail() {
    when(notificadorEmail.getTipo()).thenReturn(TipoMedioDeContacto.EMAIL);

    NotificadorFactory factory = new NotificadorFactory(List.of(notificadorEmail));
    Notificador resultado = factory.obtenerNotificador(TipoMedioDeContacto.EMAIL);

    assertEquals(notificadorEmail, resultado);
  }

  @Test
  void obtenerNotificador_conTelefono_devuelveNotificadorSMS() {
    when(notificadorSMS.getTipo()).thenReturn(TipoMedioDeContacto.TELEFONO);

    NotificadorFactory factory = new NotificadorFactory(List.of(notificadorSMS));
    Notificador resultado = factory.obtenerNotificador(TipoMedioDeContacto.TELEFONO);

    assertEquals(notificadorSMS, resultado);
  }

  @Test
  void obtenerNotificador_conWhatsapp_devuelveNotificadorWhatsapp() {
    when(notificadorEmail.getTipo()).thenReturn(TipoMedioDeContacto.EMAIL);
    when(notificadorSMS.getTipo()).thenReturn(TipoMedioDeContacto.TELEFONO);
    when(notificadorWhatsapp.getTipo()).thenReturn(TipoMedioDeContacto.WHATSAPP);

    NotificadorFactory factory = new NotificadorFactory(
        List.of(notificadorEmail, notificadorSMS, notificadorWhatsapp)
    );

    assertEquals(notificadorWhatsapp,
        factory.obtenerNotificador(TipoMedioDeContacto.WHATSAPP));
  }

  @Test
  void obtenerNotificador_conListaVacia_lanzaExcepcion() {
    NotificadorFactory factoryVacio = new NotificadorFactory(List.of());

    assertThrows(DatoInvalidoException.class,
        () -> factoryVacio.obtenerNotificador(TipoMedioDeContacto.EMAIL));
  }
}