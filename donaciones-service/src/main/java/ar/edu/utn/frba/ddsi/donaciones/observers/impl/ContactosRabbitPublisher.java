package ar.edu.utn.frba.ddsi.donaciones.observers.impl;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.ContactosActualizadosEvent;
import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.ContactosActualizadosEvent.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaAdministradora.PersonaAdministradora;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroAdministrador;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroEntidadBeneficiaria;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * Publica en RabbitMQ los contactos de cada destinatario cuando se registra o se modifica
 * (reemplaza la llamada HTTP PUT /destinatarios de notificaciones-service).
 *
 * <p>Es asincrónico: si notificaciones está caído, el evento espera en su cola y se procesa cuando
 * vuelve. Si el que está caído es RabbitMQ, el evento se pierde y queda en el log; para cubrir ese
 * caso haría falta un Transactional Outbox (bonus de la entrega 6).</p>
 */
@Component
public class ContactosRabbitPublisher implements ObservadorRegistroDonante,
        ObservadorRegistroEntidadBeneficiaria, ObservadorRegistroAdministrador {

    private static final Logger log = LoggerFactory.getLogger(ContactosRabbitPublisher.class);

    /** Routing key del evento; notificaciones ata su cola a esta misma clave. */
    public static final String ROUTING_KEY = "donaciones.contactos.actualizados";

    private static final String DONANTE = "DONANTE";
    private static final String ENTIDAD_BENEFICIARIA = "ENTIDAD_BENEFICIARIA";
    private static final String ADMINISTRADOR = "ADMINISTRADOR";

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public ContactosRabbitPublisher(RabbitTemplate rabbitTemplate,
                                    @Value("${donatrack.events.exchange}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    /** Del donante solo se publica el medio predeterminado: es por donde se le avisa. */
    @Override
    public void donanteRegistrado(PersonaDonante donante) {
        MedioDeContacto medio = donante.getMedioPredeterminado();
        if (medio == null) {
            log.warn("Donante {} sin medio de contacto predeterminado, no se publican contactos", donante.getId());
            return;
        }
        publicar(DONANTE, donante.getId(), List.of(new Contacto(medio.getMedio(), medio.getContacto())));
    }

    /** De la entidad se publican los emails de todos sus representantes: a todos se les avisa. */
    @Override
    public void entidadRegistrada(EntidadBeneficiaria entidad) {
        List<Contacto> contactos = entidad.getRepresentantes().stream()
                .map(Representante::getCorreoElectronico)
                .filter(Objects::nonNull)
                .map(mail -> new Contacto(TipoMedioDeContacto.EMAIL, mail))
                .toList();
        if (contactos.isEmpty()) {
            log.warn("Entidad {} sin representantes con email, no se publican contactos", entidad.getId());
            return;
        }
        publicar(ENTIDAD_BENEFICIARIA, entidad.getId(), contactos);
    }

    @Override
    public void administradorRegistrado(PersonaAdministradora administrador) {
        publicar(ADMINISTRADOR, administrador.getId(),
                List.of(new Contacto(TipoMedioDeContacto.EMAIL, administrador.getEmail())));
    }

    private void publicar(String tipo, Long idExterno, List<Contacto> contactos) {
        ContactosActualizadosEvent evento = new ContactosActualizadosEvent(tipo, idExterno, contactos);
        try {
            rabbitTemplate.convertAndSend(exchange, ROUTING_KEY, evento);
            log.info("Contactos de {} {} publicados en RabbitMQ", tipo, idExterno);
        } catch (AmqpException e) {
            // El registro ya se guardó: no se deshace porque RabbitMQ no responda
            log.error("No se pudieron publicar los contactos de {} {}: {}", tipo, idExterno, e.getMessage());
        }
    }
}
