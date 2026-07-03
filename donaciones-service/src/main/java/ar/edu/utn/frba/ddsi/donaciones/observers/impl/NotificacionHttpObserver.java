package ar.edu.utn.frba.ddsi.donaciones.observers.impl;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.dto.DestinatarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroEntidadBeneficiaria;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class NotificacionHttpObserver implements ObservadorDonaciones, ObservadorRegistroDonante, ObservadorRegistroEntidadBeneficiaria {

    private static final Logger log = LoggerFactory.getLogger(NotificacionHttpObserver.class);

    private final RestClient restClient;

    @Value("${notificaciones.service.url}")
    private String notificacionesUrl;

    public NotificacionHttpObserver() {
        this.restClient = RestClient.create();
    }

    @Override
    public void donanteRegistrado(PersonaDonante donante) {
        MedioDeContacto medio = donante.getMedioPredeterminado();
        if (medio == null) {
            log.warn("Donante {} sin medio de contacto predeterminado, no se registra como destinatario", donante.getId());
            return;
        }
        registrarDestinatario(donante.getId(), medio);
    }

    @Override
    public void entidadRegistrada(EntidadBeneficiaria entidad) {
        List<Representante> representantes = entidad.getRepresentantes();
        for (int i = 0; i < representantes.size(); i++) {
            Representante rep = representantes.get(i);
            MedioDeContacto medio = new MedioDeContacto(TipoMedioDeContacto.EMAIL, rep.getCorreoElectronico());
            registrarDestinatario(idRepresentante(entidad.getId(), i), medio);
        }
    }

    @Override
    public void donacionAsignada(DonacionIndependiente donacion, Necesidad necesidadAsignada) {
        notificarDonante(donacion, necesidadAsignada);
        notificarEntidadBeneficiaria(donacion, necesidadAsignada);
    }

    @Override
    public void donanteInactivo(PersonaDonante donante) {
        if (donante.getMedioPredeterminado() == null) {
            log.warn("Donante {} sin medio de contacto predeterminado, se omite notificación", donante.getId());
            return;
        }

        enviar(
                donante.getId(),
                "Te extrañamos en DonaTrack",
                "Hace más de 20 días que no realizás una donación. ¡Tu aporte hace la diferencia!"
        );
    }

    private void notificarDonante(DonacionIndependiente donacion, Necesidad necesidad) {
        PersonaDonante donante = donacion.getDonante();
        if (donante.getMedioPredeterminado() == null) {
            log.warn("Donante {} sin medio predeterminado", donante.getId());
            return;
        }

        String entidadNombre = necesidad.getEntidad().getRazonSocial();
        String texto = String.format(
                "Tu donación de %s fue asignada a %s.",
                donacion.getSubcategoria().getNombre(),
                entidadNombre
        );

        enviar(donante.getId(), "Tu donación fue asignada", texto);
    }

    private void notificarEntidadBeneficiaria(DonacionIndependiente donacion, Necesidad necesidad) {
        EntidadBeneficiaria entidad = necesidad.getEntidad();
        List<Representante> representantes = entidad.getRepresentantes();

        if (representantes.isEmpty()) {
            log.warn("Entidad {} sin representantes, se omite notificación", entidad.getId());
            return;
        }

        String texto = String.format(
                "Se te asignó una donación de %s (%.0f %s).",
                donacion.getSubcategoria().getNombre(),
                donacion.getCantidadTotal(),
                donacion.getUnidad()
        );

        for (int i = 0; i < representantes.size(); i++) {
            enviar(idRepresentante(entidad.getId(), i), "Nueva donación asignada", texto);
        }
    }

    private long idRepresentante(Long entidadId, int indice) {
        return -((entidadId * 1000) + indice + 1);
    }

    private void registrarDestinatario(Long id, MedioDeContacto medio) {
        DestinatarioRequest request = new DestinatarioRequest(id, medio.getContacto(), medio.getMedio());
        try {
            restClient.post()
                    .uri(notificacionesUrl + "/destinatarios")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Destinatario {} registrado en notificaciones-service", id);
        } catch (Exception e) {
            log.error("Error registrando destinatario {} en notificaciones-service: {}", id, e.getMessage());
        }
    }

    private void enviar(Long destinatarioId, String asunto, String texto) {
        NotificacionRequest request = new NotificacionRequest(destinatarioId, asunto, texto);
        try {
            restClient.post()
                    .uri(notificacionesUrl + "/notificaciones")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Notificación enviada a destinatario {}", destinatarioId);
        } catch (Exception e) {
            log.error("Error enviando notificación a destinatario {}: {}", destinatarioId, e.getMessage());
        }
    }
}
