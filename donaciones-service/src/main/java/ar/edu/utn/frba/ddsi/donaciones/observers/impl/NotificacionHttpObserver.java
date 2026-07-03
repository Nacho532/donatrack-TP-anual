package ar.edu.utn.frba.ddsi.donaciones.observers.impl;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.dto.DestinatarioRequest;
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
import ar.edu.utn.frba.ddsi.donaciones.repositories.PersonaAdministradoraRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class NotificacionHttpObserver implements ObservadorDonaciones, ObservadorRegistroDonante,
        ObservadorRegistroEntidadBeneficiaria, ObservadorRegistroAdministrador {

    private static final Logger log = LoggerFactory.getLogger(NotificacionHttpObserver.class);

    private final RestClient restClient;
    private final PersonaAdministradoraRepository administradoraRepository;

    @Value("${notificaciones.service.url}")
    private String notificacionesUrl;

    public NotificacionHttpObserver(PersonaAdministradoraRepository administradoraRepository) {
        this.restClient = RestClient.create();
        this.administradoraRepository = administradoraRepository;
    }

    @Override
    public void administradorRegistrado(PersonaAdministradora administrador) {
        registrarDestinatario(administrador.getId(), new MedioDeContacto(TipoMedioDeContacto.EMAIL, administrador.getEmail()));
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
                donante.getId(),
                "Te extrañamos en DonaTrack",
                "Hace más de 20 días que no realizás una donación. ¡Tu aporte hace la diferencia!"
        );
    }

    @Override
    public void rutaIniciada(DonacionIndependiente donacion, String linkSeguimiento) {
        EntidadBeneficiaria entidad = entidadDe(donacion);
        String nombreBien = donacion.getSubcategoria().getNombre();

        notificarDonante(donacion, "Tu donación está en camino", String.format(
                "El camión salió a entregar tu donación de %s. Seguí el recorrido en el mapa: %s",
                nombreBien, linkSeguimiento
        ));

        if (entidad != null) {
            notificarEntidadBeneficiaria(entidad, "Una entrega está en camino", String.format(
                    "El camión con la donación de %s inició el recorrido hacia tu entidad. Seguilo en el mapa: %s",
                    nombreBien, linkSeguimiento
            ));
        }
    }

    @Override
    public void entregaExitosa(DonacionIndependiente donacion, String camionPatente, String fechaHoraEvento) {
        EntidadBeneficiaria entidad = entidadDe(donacion);
        String nombreBien = donacion.getSubcategoria().getNombre();

        notificarDonante(donacion, "Tu donación fue entregada", String.format(
                "Tu donación de %s fue entregada con éxito. Comprobante: camión %s, %s.",
                nombreBien, camionPatente, fechaHoraEvento
        ));

        if (entidad != null) {
            notificarEntidadBeneficiaria(entidad, "Donación recibida", String.format(
                    "Se confirmó la recepción de la donación de %s. Comprobante: camión %s, %s.",
                    nombreBien, camionPatente, fechaHoraEvento
            ));
        }
    }

    @Override
    public void entregaFallida(DonacionIndependiente donacion, String motivo) {
        EntidadBeneficiaria entidad = entidadDe(donacion);
        String nombreBien = donacion.getSubcategoria().getNombre();

        notificarDonante(donacion, "Hubo un problema con tu entrega", String.format(
                "La entrega de tu donación de %s no pudo concretarse. Motivo: %s.",
                nombreBien, motivo
        ));

        if (entidad != null) {
            notificarEntidadBeneficiaria(entidad, "La entrega no pudo concretarse", String.format(
                    "No se pudo concretar la entrega de la donación de %s. Motivo: %s.",
                    nombreBien, motivo
            ));
        }

        List<PersonaAdministradora> administradores = administradoraRepository.findAll();
        if (administradores.isEmpty()) {
            log.warn("No hay personas administradoras registradas, se omite el aviso de entrega fallida");
            return;
        }

        String textoAdmin = String.format(
                "La donación %d (%s) no pudo entregarse. Motivo: %s.",
                donacion.getId(), nombreBien, motivo
        );
        for (PersonaAdministradora administrador : administradores) {
            enviar(administrador.getId(), "Entrega fallida - requiere revisión", textoAdmin);
        }
    }

    private EntidadBeneficiaria entidadDe(DonacionIndependiente donacion) {
        Necesidad necesidad = donacion.getNecesidadConfirmada();
        return necesidad != null ? necesidad.getEntidad() : null;
    }

    private void notificarDonante(DonacionIndependiente donacion, String asunto, String texto) {
        PersonaDonante donante = donacion.getDonante();
        if (donante.getMedioPredeterminado() == null) {
            log.warn("Donante {} sin medio predeterminado", donante.getId());
            return;
        }
        enviar(donante.getId(), asunto, texto);
    }

    private void notificarEntidadBeneficiaria(EntidadBeneficiaria entidad, String asunto, String texto) {
        List<Representante> representantes = entidad.getRepresentantes();
        if (representantes.isEmpty()) {
            log.warn("Entidad {} sin representantes, se omite notificación", entidad.getId());
            return;
        }

        for (int i = 0; i < representantes.size(); i++) {
            enviar(idRepresentante(entidad.getId(), i), asunto, texto);
        }
    }

    private long idRepresentante(Long entidadId, int indice) {
        return -((entidadId * 1000) + indice + 1);
    }

    private void registrarDestinatario(long id, MedioDeContacto medio) {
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

    private void enviar(long destinatarioId, String asunto, String texto) {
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
