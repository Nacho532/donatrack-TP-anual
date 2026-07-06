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
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Notifica al Servicio de Logística cuando una donación queda ASIGNADA a una
 * entidad beneficiaria, para que la incorpore como pendiente de ruta
 * (equivalente al paso 6 del flujo Donaciones -> Logística).
 * <p>
 * Se registra como un {@link ObservadorDonaciones} más: Spring lo inyecta
 * automáticamente en la lista que recibe {@code AsignacionService}, junto a
 * {@link NotificacionHttpObserver}, sin que haya que modificar ese servicio.
 */
@Component
public class LogisticaHttpObserver implements ObservadorDonaciones {

    private static final Logger log = LoggerFactory.getLogger(LogisticaHttpObserver.class);

    private final RestClient restClient;

    @Value("${logistica.service.url}")
    private String logisticaUrl;

    public LogisticaHttpObserver() {
        this.restClient = RestClient.create();
    }

    @Override
    public void donacionAsignada(DonacionIndependiente donacion, Necesidad necesidadAsignada) {
        EntidadBeneficiaria entidad = necesidadAsignada.getEntidad();

        var request = new LogisticaDonacionRequest(
                donacion.getId(),
                entidad.getId(),
                entidad.getRazonSocial(),
                entidad.getDireccion(),
                entidad.getTelefono(),
                donacion.getSubcategoria().getNombre(),
                donacion.getCantidadTotal(),
                donacion.getUnidad(),
                donacion.getVolumenM3(),
                donacion.getFechaAsignacion()
        );

        try {
            restClient.post()
                    .uri(logisticaUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Donación {} notificada a logística-service", donacion.getId());
        } catch (Exception e) {
            log.error("Error notificando donación {} a logística: {}", donacion.getId(), e.getMessage());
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
