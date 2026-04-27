package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.MedioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.transicionInvalida.TransicionInvalidaException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.CambioDeEstado.CambioDeEstado;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.PoliticaDeReintento.PoliticaReintento;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.EstadoDeNotificacion;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class NotificacionesTests {

    private Notificacion crearNotificacionPendiente() {
        return new Notificacion(
            "notif-001",
            "donante-123",
            new MedioDeContacto(TipoMedioDeContacto.EMAIL, "test@mail.com"),
            new Mensaje("Asunto", "Cuerpo"),
            new PoliticaReintento(3, Duration.ofMinutes(5))
        );
    }

    @Test
    void registrarCambioEstado_dePendienteAEnProceso() {
        Notificacion notif = crearNotificacionPendiente();

        notif.registrarCambioEstado(EstadoDeNotificacion.EN_PROCESO, "Inicio");
        assertEquals(EstadoDeNotificacion.EN_PROCESO, notif.getEstado());
    }

    @Test
    void deberiaReintentar_sinIntentos_retornaTrue() {
        Notificacion notif = crearNotificacionPendiente();

        assertTrue(notif.deberiaReintentar());
    }

    @Test
    void registrarCambioEstado_dePendienteAEnProceso_actualizaEstadoYAgregaHistorial() {
        Notificacion notif = crearNotificacionPendiente();

        notif.registrarCambioEstado(EstadoDeNotificacion.EN_PROCESO, "Inicio de envío");

        assertEquals(EstadoDeNotificacion.EN_PROCESO, notif.getEstado());
        assertEquals(1, notif.getHistorialEstados().size());

        CambioDeEstado cambio = notif.getHistorialEstados().get(0);
        assertEquals(EstadoDeNotificacion.PENDIENTE, cambio.getEstadoAnterior());
        assertEquals(EstadoDeNotificacion.EN_PROCESO, cambio.getEstadoNuevo());
        assertEquals("Inicio de envío", cambio.getMotivo());
        assertNotNull(cambio.getFechaCambio());
    }

    @Test
    void registrarCambioEstado_multiples_conservaTodoElHistorial() {
        Notificacion notif = crearNotificacionPendiente();

        notif.registrarCambioEstado(EstadoDeNotificacion.EN_PROCESO, "Procesando");
        notif.registrarCambioEstado(EstadoDeNotificacion.ENVIADA, "Envío exitoso");

        assertEquals(EstadoDeNotificacion.ENVIADA, notif.getEstado());
        assertEquals(2, notif.getHistorialEstados().size());
    }

    @Test
    void registrarCambioEstado_aReintentando_incrementaIntentos() {
        Notificacion notif = crearNotificacionPendiente();
        notif.registrarCambioEstado(EstadoDeNotificacion.EN_PROCESO, "Procesando");
        notif.registrarCambioEstado(EstadoDeNotificacion.REINTENTANDO, "Falló conexión");

        assertEquals(1, notif.getIntentosRealizados());
    }

    @Test
    void registrarCambioEstado_transicionInvalida_lanzaExcepcion() {
        Notificacion notif = crearNotificacionPendiente();
        notif.registrarCambioEstado(EstadoDeNotificacion.EN_PROCESO, "Procesando");
        notif.registrarCambioEstado(EstadoDeNotificacion.ENVIADA, "OK");

        assertThrows(TransicionInvalidaException.class, () ->
            notif.registrarCambioEstado(EstadoDeNotificacion.PENDIENTE, "Volver atrás")
        );
    }

    @Test
    void deberiaReintentar_agotadosTodosLosIntentos_retornaFalse() {
        Notificacion notif = crearNotificacionPendiente();

        notif.registrarCambioEstado(EstadoDeNotificacion.EN_PROCESO, "Intento 1");
        notif.registrarCambioEstado(EstadoDeNotificacion.REINTENTANDO, "Fallo 1");
        notif.registrarCambioEstado(EstadoDeNotificacion.EN_PROCESO, "Intento 2");
        notif.registrarCambioEstado(EstadoDeNotificacion.REINTENTANDO, "Fallo 2");
        notif.registrarCambioEstado(EstadoDeNotificacion.EN_PROCESO, "Intento 3");
        notif.registrarCambioEstado(EstadoDeNotificacion.REINTENTANDO, "Fallo 3");

        assertFalse(notif.deberiaReintentar());
    }

    @Test
    void deberiaReintentar_yaEnviada_retornaFalse() {
        Notificacion notif = crearNotificacionPendiente();
        notif.registrarCambioEstado(EstadoDeNotificacion.EN_PROCESO, "Procesando");
        notif.registrarCambioEstado(EstadoDeNotificacion.ENVIADA, "OK");

        assertFalse(notif.deberiaReintentar());
    }
}