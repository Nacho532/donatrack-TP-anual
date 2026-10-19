package ar.edu.utn.frba.ddsi.donaciones.observers.impl;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.dto.ContactosDestinatarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaAdministradora.PersonaAdministradora;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroAdministrador;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroEntidadBeneficiaria;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

/**
 * Mantiene al día los contactos en notificaciones-service y le pide notificaciones.
 *
 * <p>Los destinatarios se identifican por tipo + id (DONANTE, ENTIDAD_BENEFICIARIA, ADMINISTRADOR);
 * antes se mandaba un Long suelto y los ids de donantes, administradores y entidades se pisaban.</p>
 *
 * <p>Las notificaciones de logística (ruta iniciada, entrega exitosa y entrega fallida) ya no salen de
 * acá: notificaciones-service las envía al consumir los eventos que logistica publica en RabbitMQ.
 * Antes se enviaban por los dos caminos y la gente recibía el aviso duplicado.</p>
 */
@Component
@Order(2)
public class NotificacionHttpObserver implements ObservadorDonaciones, ObservadorRegistroDonante,
        ObservadorRegistroEntidadBeneficiaria, ObservadorRegistroAdministrador {

    private static final Logger log = LoggerFactory.getLogger(NotificacionHttpObserver.class);

    private static final String DONANTE = "DONANTE";
    private static final String ENTIDAD_BENEFICIARIA = "ENTIDAD_BENEFICIARIA";
    private static final String ADMINISTRADOR = "ADMINISTRADOR";

    private final RestClient restClient;

    @Value("${notificaciones.service.url}")
    private String notificacionesUrl;

    public NotificacionHttpObserver() {
        this.restClient = RestClient.create();
    }

    @Override
    public void administradorRegistrado(PersonaAdministradora administrador) {
        registrarDestinatario(ADMINISTRADOR, administrador.getId(),
                List.of(new MedioDeContacto(TipoMedioDeContacto.EMAIL, administrador.getEmail())));
    }

    @Override
    public void donanteRegistrado(PersonaDonante donante) {
        MedioDeContacto medio = donante.getMedioPredeterminado();
        if (medio == null) {
            log.warn("Donante {} sin medio de contacto predeterminado, no se registra como destinatario", donante.getId());
            return;
        }
        registrarDestinatario(DONANTE, donante.getId(), List.of(medio));
    }

    @Override
    public void entidadRegistrada(EntidadBeneficiaria entidad) {
        // Todos los representantes quedan como contactos de la entidad: notificaciones les escribe a todos.
        List<MedioDeContacto> contactos = entidad.getRepresentantes().stream()
                .map(Representante::getCorreoElectronico)
                .filter(Objects::nonNull)
                .map(mail -> new MedioDeContacto(TipoMedioDeContacto.EMAIL, mail))
                .toList();
        if (contactos.isEmpty()) {
            log.warn("Entidad {} sin representantes con mail, no se registra como destinataria", entidad.getId());
            return;
        }
        registrarDestinatario(ENTIDAD_BENEFICIARIA, entidad.getId(), contactos);
    }

    @Override
    public void donacionAsignada(DonacionIndependiente donacion, Necesidad necesidadAsignada) {
        EntidadBeneficiaria entidad = necesidadAsignada.getEntidad();

        String textoDonante = String.format(
                "Tu donación de %s fue asignada a %s.",
                donacion.getSubcategoria().getNombre(),
                entidad.getRazonSocial()
        );
        notificarDonante(donacion, "Tu donación fue asignada", textoDonante);

        String textoEntidad = String.format(
                "Se te asignó una donación de %s (%.0f %s).",
                donacion.getSubcategoria().getNombre(),
                donacion.getCantidadTotal(),
                donacion.getUnidad()
        );
        notificarEntidadBeneficiaria(entidad, "Nueva donación asignada", textoEntidad);
    }

    @Override
    public void donanteInactivo(PersonaDonante donante) {
        if (donante.getMedioPredeterminado() == null) {
            log.warn("Donante {} sin medio de contacto predeterminado, se omite notificación", donante.getId());
            return;
        }

        enviar(
                DONANTE,
                donante.getId(),
                "Te extrañamos en DonaTrack",
                "Hace más de 20 días que no realizás una donación. ¡Tu aporte hace la diferencia!"
        );
    }

    // Las tres notificaciones de logística las envía notificaciones-service a partir de los eventos
    // que logistica publica en RabbitMQ (inicio de ruta, entrega exitosa y entrega fallida, esta
    // última también a las personas administradoras). Acá no se notifica para no duplicar avisos.

    @Override
    public void rutaIniciada(DonacionIndependiente donacion, String linkSeguimiento) {
        // Ver comentario arriba.
    }

    @Override
    public void entregaExitosa(DonacionIndependiente donacion, String camionPatente, String fechaHoraEvento) {
        // Ver comentario arriba.
    }

    @Override
    public void entregaFallida(DonacionIndependiente donacion, String motivo) {
        // Ver comentario arriba.
    }

    private void notificarDonante(DonacionIndependiente donacion, String asunto, String texto) {
        PersonaDonante donante = donacion.getDonante();
        if (donante.getMedioPredeterminado() == null) {
            log.warn("Donante {} sin medio predeterminado", donante.getId());
            return;
        }
        enviar(DONANTE, donante.getId(), asunto, texto);
    }

    private void notificarEntidadBeneficiaria(EntidadBeneficiaria entidad, String asunto, String texto) {
        if (entidad.getRepresentantes().isEmpty()) {
            log.warn("Entidad {} sin representantes, se omite notificación", entidad.getId());
            return;
        }
        // notificaciones-service le escribe a cada representante registrado de la entidad.
        enviar(ENTIDAD_BENEFICIARIA, entidad.getId(), asunto, texto);
    }

    private void registrarDestinatario(String tipo, long id, List<MedioDeContacto> medios) {
        ContactosDestinatarioRequest request = new ContactosDestinatarioRequest(medios.stream()
                .map(m -> new ContactosDestinatarioRequest.Contacto(m.getMedio(), m.getContacto()))
                .toList());
        try {
            restClient.put()
                    .uri(notificacionesUrl + "/destinatarios/{tipo}/{id}", tipo, id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Destinatario {} {} registrado en notificaciones-service", tipo, id);
        } catch (Exception e) {
            log.error("Error registrando destinatario {} {} en notificaciones-service: {}", tipo, id, e.getMessage());
        }
    }

    private void enviar(String tipo, long destinatarioId, String asunto, String texto) {
        NotificacionRequest request = new NotificacionRequest(tipo, destinatarioId, asunto, texto);
        try {
            restClient.post()
                    .uri(notificacionesUrl + "/notificaciones")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Notificación enviada a {} {}", tipo, destinatarioId);
        } catch (Exception e) {
            log.error("Error enviando notificación a {} {}: {}", tipo, destinatarioId, e.getMessage());
        }
    }
}
