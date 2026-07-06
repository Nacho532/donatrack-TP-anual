package ar.edu.utn.frba.ddsi.notificaciones.infrastructure;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.InicioRutaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;


@Component
public class LogisticaEventListener {
    private static final Logger log = LoggerFactory.getLogger(LogisticaEventListener.class);
    private final NotificacionService notificacionService;

    public LogisticaEventListener(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;

    }

    @RabbitListener(queues = "${donatrack.events.queues.inicio-ruta}")
    public void onInicioRuta(InicioRutaEvent event) {
        if (event == null) return;
        log.info("Evento RabbitMQ recibido - InicioRuta: rutaId={}", event.rutaId());

        String asunto = "Donacion en camino";
        String texto = "El camion inicio su recorrido. Podes seguirlo en aca: " + event.linkSeguimiento();

        for (Long donanteId : event.donantesIds()) {
            try {
                notificacionService.procesarNotificacion(new NotificacionRequest(donanteId, asunto, texto));
            } catch (Exception e) {
                log.error("Error al notificar inicio de ruta al donanteId={}: {}", donanteId, e.getMessage());
            }
        }

        for (Long entidadId : event.entidadesBeneficiariasIds()) {
            try {
                notificacionService.procesarNotificacion(new NotificacionRequest(entidadId, asunto, texto));
            } catch (Exception e) {
                log.error("Error al notificar inicio de ruta a la entidadId={}: {}", entidadId, e.getMessage());
            }
        }
    }

    @RabbitListener(queues = "${donatrack.events.queues.entrega-exitosa}")
    public void onEntregaExitosa(EntregaExitosaEvent event) {
        if (event == null) return;
        log.info("Evento RabbitMQ recibido - EntregaExitosa: donacionId={}", event.donacionId());

        String asunto = "Donación entregada con exito";
        String texto = String.format(
                "La donación N° %d fue recibida satisfactoriamente por la entidad el dia %s. Vehiculo responsable: %s.",
                event.donacionId(), event.fechaYHora(), event.patenteCamion()
        );


        try {
            notificacionService.procesarNotificacion(new NotificacionRequest(event.donanteId(), asunto, texto));
        } catch (Exception e) {
            log.error("Error al notificar éxito de entrega al donanteId={}: {}", event.donanteId(), e.getMessage());
        }

        try {
            notificacionService.procesarNotificacion(new NotificacionRequest(event.entidadBeneficiariaId(), asunto, texto));
        } catch (Exception e) {
            log.error("Error al notificar éxito de entrega a la entidadId={}: {}", event.entidadBeneficiariaId(), e.getMessage());
        }
    }

    @RabbitListener(queues = "${donatrack.events.queues.entrega-fallida}")
    public void onEntregaFallida(EntregaFallidaEvent event) {
        if (event == null) return;
        log.info("Evento RabbitMQ recibido - EntregaFallida: donacionId={}", event.donacionId());

        String asunto = "Novedades sobre el estado de la entrega";
        String texto = String.format(
                "No se pudo concretar la entrega de la donación N° %d. Motivo informado: %s",
                event.donacionId(), event.motivo()
        );

        try {
            notificacionService.procesarNotificacion(new NotificacionRequest(event.donanteId(), asunto, texto));
        } catch (Exception e) {
            log.error("Error al notificar fallo de entrega al donanteId={}: {}", event.donanteId(), e.getMessage());
        }

        try {
            notificacionService.procesarNotificacion(new NotificacionRequest(event.entidadBeneficiariaId(), asunto, texto));
        } catch (Exception e) {
            log.error("Error al notificar fallo de entrega a la entidadId={}: {}", event.entidadBeneficiariaId(), e.getMessage());
        }

    }
}

