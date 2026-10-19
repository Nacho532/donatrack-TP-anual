package ar.edu.utn.frba.ddsi.donaciones.observers.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.IncentivosDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroDonacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

@Component
public class IncentivosHttpObserver implements ObservadorRegistroDonacion {

    private static final Logger log = LoggerFactory.getLogger(IncentivosHttpObserver.class);

    private final RestClient restClient;

    @Value("${incentivos.service.url}")
    private String incentivosUrl;

    public IncentivosHttpObserver() {
        this.restClient = RestClient.create();
    }

    @Override
    public void donacionRegistrada(PersonaDonante donante, DonacionIndependiente donacion) {
        // Construir el body como un record inline o un DTO separado
        var request = new IncentivosDonacionRequest(
                donacion.getId(),
                donante.getNombre(),
                donante.getId(),
                (int) donacion.getCantidadTotal(),
                donacion.getSubcategoria().getNombre(),
                LocalDate.now(),
                donante.getMedioPredeterminado().getContacto(),
                donante.getMedioPredeterminado().getMedio()
        );

        try {
            restClient.post()
                    .uri(incentivosUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Donación {} notificada a incentivos-service", donacion.getId());
        } catch (Exception e) {
            log.error("Error notificando donación {} a incentivos: {}", donacion.getId(), e.getMessage());
        }
    }
}
