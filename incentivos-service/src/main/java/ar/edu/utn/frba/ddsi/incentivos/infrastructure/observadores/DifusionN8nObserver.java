package ar.edu.utn.frba.ddsi.incentivos.infrastructure.observadores;

import ar.edu.utn.frba.ddsi.incentivos.observers.MisionCumplida;
import ar.edu.utn.frba.ddsi.incentivos.observers.ObservadorIncentivos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

/**
 * Difusión de insignias: cada vez que un donante obtiene una insignia, dispara el flujo de n8n
 * (webhook) que arma la imagen de la insignia y la publica en una red social mencionando al donante.
 * El flujo está exportado en n8n/difusion-insignias.json.
 *
 * <p>Si la URL está vacía la difusión queda apagada. Si n8n no responde se registra en el log y se
 * sigue: la insignia ya se otorgó y no depende de la publicación.</p>
 */
@Component
public class DifusionN8nObserver implements ObservadorIncentivos {

    private static final Logger log = LoggerFactory.getLogger(DifusionN8nObserver.class);

    private final RestClient restClient;
    private final String webhookUrl;

    public DifusionN8nObserver(@Value("${incentivos.n8n.webhook-url:}") String webhookUrl) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(3));
        fabrica.setReadTimeout(Duration.ofSeconds(10));
        this.restClient = RestClient.builder().requestFactory(fabrica).build();
        this.webhookUrl = webhookUrl;
    }

    /** Lo que recibe el webhook de n8n. */
    public record InsigniaObtenida(Long donanteId, String nombreDonante, String insignia, String descripcion,
                            String categoria, String texto) {}

    @Override
    public void misionCumplida(MisionCumplida datos) {
        if (webhookUrl == null || webhookUrl.isBlank()) {
            return;
        }
        String texto = "¡" + datos.nombreDonante() + " obtuvo la insignia «" + datos.mision() + "» en DonaTrack! "
                + "Gracias por sumar tu ayuda como " + datos.categoria() + ". #DonaTrack";
        InsigniaObtenida cuerpo = new InsigniaObtenida(datos.donanteId(), datos.nombreDonante(), datos.mision(),
                datos.descripcion(), datos.categoria(), texto);
        try {
            restClient.post()
                    .uri(webhookUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(cuerpo)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Insignia '{}' del donante {} enviada a n8n para difundir", datos.mision(), datos.donanteId());
        } catch (RestClientException e) {
            log.warn("No se pudo enviar a n8n la insignia del donante {}: {}", datos.donanteId(), e.getMessage());
        }
    }
}
