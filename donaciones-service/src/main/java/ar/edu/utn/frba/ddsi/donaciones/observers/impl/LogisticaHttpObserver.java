package ar.edu.utn.frba.ddsi.donaciones.observers.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.LogisticaDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorDonaciones;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

/**
 * Notifica al Servicio de Logística cuando una donación queda ASIGNADA a una
 * entidad beneficiaria, para que la incorpore como pendiente de ruta
 * (equivalente al paso 6 del flujo Donaciones -> Logística).
 * <p>
 * Se registra como un {@link ObservadorDonaciones} más: Spring lo inyecta
 * automáticamente en la lista que recibe {@code AsignacionService}, junto a
 * {@link NotificacionesRabbitPublisher}, sin que haya que modificar ese servicio.
 */
@Component
@Order(1)
public class LogisticaHttpObserver implements ObservadorDonaciones {

    private static final Logger log = LoggerFactory.getLogger(LogisticaHttpObserver.class);

    private final RestClient restClient;

    @Value("${logistica.service.url}")
    private String logisticaUrl;

    /** Clave compartida que exige el endpoint interno de logística (header X-Clave-Interna). */
    @Value("${servicios.clave-interna:}")
    private String claveInterna;

    public LogisticaHttpObserver() {
        this.restClient = RestClient.create();
    }

    @Override
    public void donacionAsignada(DonacionIndependiente donacion, Necesidad necesidadAsignada) {
        EntidadBeneficiaria entidad = necesidadAsignada.getEntidad();

        var request = new LogisticaDonacionRequest(
                donacion.getId(),
                entidad.getId(),
                donacion.getDonante() != null ? donacion.getDonante().getId() : null,
                entidad.getRazonSocial(),
                entidad.getDireccion(),
                entidad.getTelefono(),
                donacion.getSubcategoria().getNombre(),
                donacion.getCantidadTotal(),
                donacion.getUnidad(),
                donacion.getVolumenM3(),
                donacion.getFechaAsignacion(),
                entidad.getLatitud(),
                entidad.getLongitud()
        );

        try {
            restClient.post()
                    .uri(logisticaUrl)
                    .header("X-Clave-Interna", claveInterna)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Donación {} notificada a logística-service", donacion.getId());
        } catch (RestClientException e) {
            log.error("Error notificando donación {} a logística: {}", donacion.getId(), e.getMessage());
            // Sin logística la donación nunca se entregaría: se cancela la asignación entera
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo enviar la donación a logística, así que la asignación no se guardó. Intentá nuevamente.", e);
        }
    }

    @Override
    public void donanteInactivo(PersonaDonante donante) {
        // Este observer sólo reacciona a asignaciones; la inactividad de un
        // donante no le interesa a Logística.
    }

    @Override
    public void rutaIniciada(DonacionIndependiente donacion, String linkSeguimiento) {
        // Estos eventos los origina el propio Servicio de Logística vía PATCH;
        // no tiene sentido que este observer se los reenvíe.
    }

    @Override
    public void entregaExitosa(DonacionIndependiente donacion, String camionPatente, String fechaHoraEvento) {
    }

    @Override
    public void entregaFallida(DonacionIndependiente donacion, String motivo) {
    }
}
