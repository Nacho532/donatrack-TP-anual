package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario.Destinatario;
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

public class NotificacionesTests {

    private Notificacion crearNotificacionPendiente() {
        Destinatario destinatario = new Destinatario(
                1L,
                new MedioDeContacto(TipoMedioDeContacto.EMAIL, "test@mail.com")
        );
        return new Notificacion(
                "notif-001",
                destinatario,
                new Mensaje("Asunto", "Cuerpo"),
                new PoliticaReintento(3, Duration.ofMinutes(5))
        );
    }


    @Test
    void marcarEnProceso_dePendienteAEnProceso() {
        Notificacion notif = crearNotificacionPendiente();

        notif.marcarEnProceso();
        assertEquals(EstadoDeNotificacion.EN_PROCESO, notif.getEstado());
    }

    @Test
    void deberiaReintentar_sinIntentos_retornaTrue() {
        Notificacion notif = crearNotificacionPendiente();

        assertTrue(notif.deberiaReintentar());
    }

    @Test
    void marcarEnProceso_actualizaEstadoYAgregaHistorial() {
        Notificacion notif = crearNotificacionPendiente();

        notif.marcarEnProceso();

        assertEquals(EstadoDeNotificacion.EN_PROCESO, notif.getEstado());
        assertEquals(1, notif.getHistorialEstados().size());

        CambioDeEstado cambio = notif.getHistorialEstados().get(0);
        assertEquals(EstadoDeNotificacion.PENDIENTE, cambio.getEstadoAnterior());
        assertEquals(EstadoDeNotificacion.EN_PROCESO, cambio.getEstadoNuevo());
        assertNotNull(cambio.getFechaCambio());
    }

    @Test
    void marcarEnviada_multiples_conservaTodoElHistorial() {
        Notificacion notif = crearNotificacionPendiente();

        notif.marcarEnProceso();
        notif.marcarEnviada();

        assertEquals(EstadoDeNotificacion.ENVIADA, notif.getEstado());
        assertEquals(2, notif.getHistorialEstados().size());
    }

    @Test
    void marcarReintentando_incrementaIntentos() {
        Notificacion notif = crearNotificacionPendiente();

        notif.marcarEnProceso();
        notif.marcarReintentando("Falló conexión");

        assertEquals(1, notif.getIntentosRealizados());
    }

    @Test
    void marcarEnviada_desdeEstadoFinal_lanzaExcepcion() {
        Notificacion notif = crearNotificacionPendiente();

        notif.marcarEnProceso();
        notif.marcarEnviada();

        assertThrows(TransicionInvalidaException.class, notif::marcarEnProceso);
    }

    @Test
    void deberiaReintentar_agotadosTodosLosIntentos_retornaFalse() {
        Notificacion notif = crearNotificacionPendiente();

        notif.marcarEnProceso();
        notif.marcarReintentando("Fallo 1");
        notif.marcarEnProceso();
        notif.marcarReintentando("Fallo 2");
        notif.marcarEnProceso();
        notif.marcarReintentando("Fallo 3");

        assertFalse(notif.deberiaReintentar());
    }

    @Test
    void deberiaReintentar_yaEnviada_retornaFalse() {
        Notificacion notif = crearNotificacionPendiente();

        notif.marcarEnProceso();
        notif.marcarEnviada();

        assertFalse(notif.deberiaReintentar());
    }
}
