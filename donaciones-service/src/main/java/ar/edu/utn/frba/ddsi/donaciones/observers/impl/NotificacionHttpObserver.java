package ar.edu.utn.frba.ddsi.donaciones.observers.impl;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorDonaciones;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class NotificacionHttpObserver implements ObservadorDonaciones {

    private static final Logger log = LoggerFactory.getLogger(NotificacionHttpObserver.class);

    private final RestClient restClient;

    @Value("${notificaciones.service.url}")
    private String notificacionesUrl;

    public NotificacionHttpObserver() {
        this.restClient = RestClient.create();
    }

    @Override
    public void donacionAsignada(DonacionIndependiente donacion, Necesidad necesidadAsignada) {
        notificarDonante(donacion, necesidadAsignada);
        notificarEntidadBeneficiaria(donacion, necesidadAsignada);
    }

    @Override
    public void donanteInactivo(PersonaDonante donante) {
        MedioDeContacto medio = donante.getMedioPredeterminado();
        if (medio == null) {
            log.warn("Donante {} sin medio de contacto predeterminado, se omite notificación", donante.getId());
            return;
        }

        NotificacionRequest request = new NotificacionRequest(
                donante.getId(),
                medio.getContacto(),
                medio.getMedio(),
                "Te extrañamos en DonaTrack",
                "Hace más de 20 días que no realizás una donación. ¡Tu aporte hace la diferencia!"
        );

        enviar(request);
    }

    private void notificarDonante(DonacionIndependiente donacion, Necesidad necesidad) {
        PersonaDonante donante = donacion.getDonante();
        MedioDeContacto medio = donante.getMedioPredeterminado();
        if (medio == null) {
            log.warn("Donante {} sin medio predeterminado", donante.getId());
            return;
        }

        String entidadNombre = necesidad.getEntidad().getRazonSocial();
        String texto = String.format(
                "Tu donación de %s fue asignada a %s.",
                donacion.getSubcategoria().getNombre(),
                entidadNombre
        );

        NotificacionRequest request = new NotificacionRequest(
                donante.getId(),
                medio.getContacto(),
                medio.getMedio(),
                "Tu donación fue asignada",
                texto
        );

        enviar(request);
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

        for (Representante rep : representantes) {
            NotificacionRequest request = new NotificacionRequest(
                    entidad.getId(),
                    rep.getCorreoElectronico(),
                    TipoMedioDeContacto.EMAIL,
                    "Nueva donación asignada",
                    texto
            );
            enviar(request);
        }
    }

    private void enviar(NotificacionRequest request) {
        try {
            restClient.post()
                    .uri(notificacionesUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Notificación enviada a {} por {}", request.contacto(), request.medio());
        } catch (Exception e) {
            log.error("Error enviando notificación a {}: {}", request.contacto(), e.getMessage());
        }
    }
}
