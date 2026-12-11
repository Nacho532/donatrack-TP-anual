package ar.edu.utn.frba.ddsi.incentivos.infrastructure.observadores;

import ar.edu.utn.frba.ddsi.incentivos.observers.MisionCumplida;
import ar.edu.utn.frba.ddsi.incentivos.observers.ObservadorIncentivos;
import ar.edu.utn.frba.ddsi.incentivos.observers.RankingGenerado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Difusión en redes con n8n. Cada vez que un donante obtiene una insignia, dispara el flujo (webhook) que
 * arma la imagen de la insignia y la publica mencionando al donante. Cada vez que se genera el ranking
 * mensual, manda los tres primeros al mismo flujo, que arma la imagen del podio y la publica. El campo
 * {@code tipo} ("insignia" o "ranking") le dice al flujo qué imagen armar. El flujo está exportado en
 * n8n/difusion-insignias.json.
 *
 * <p>Si la URL está vacía la difusión queda apagada. Si n8n no responde se registra en el log y se
 * sigue: la insignia o el ranking ya quedaron guardados y no dependen de la publicación.</p>
 */
@Component
public class DifusionN8nObserver implements ObservadorIncentivos {

    private static final Logger log = LoggerFactory.getLogger(DifusionN8nObserver.class);
    private static final Locale ESPANOL = Locale.forLanguageTag("es");

    private final RestClient restClient;
    private final String webhookUrl;

    public DifusionN8nObserver(@Value("${incentivos.n8n.webhook-url:}") String webhookUrl) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(3));
        fabrica.setReadTimeout(Duration.ofSeconds(10));
        this.restClient = RestClient.builder().requestFactory(fabrica).build();
        this.webhookUrl = webhookUrl;
    }

    /** Lo que recibe el webhook de n8n cuando un donante obtiene una insignia. */
    public record InsigniaObtenida(String tipo, Long donanteId, String nombreDonante, String insignia, String descripcion,
                            String categoria, String texto) {}

    /** Lo que recibe el webhook de n8n cuando se genera el ranking: {@code podio} va en una línea por puesto. */
    public record PodioDelRanking(String tipo, int anio, int mes, String titulo, String podio, String texto) {}

    @Override
    public void misionCumplida(MisionCumplida datos) {
        if (apagada()) {
            return;
        }
        String texto = "¡" + datos.nombreDonante() + " obtuvo la insignia «" + datos.mision() + "» en DonaTrack! "
                + "Gracias por sumar tu ayuda como " + datos.categoria() + ". #DonaTrack";
        enviar(new InsigniaObtenida("insignia", datos.donanteId(), datos.nombreDonante(), datos.mision(),
                datos.descripcion(), datos.categoria(), texto),
                "la insignia '" + datos.mision() + "' del donante " + datos.donanteId());
    }

    @Override
    public void rankingGenerado(RankingGenerado datos) {
        if (apagada()) {
            return;
        }
        String titulo = tituloRanking(datos);
        String podio = datos.podio().stream().map(DifusionN8nObserver::lineaPodio).collect(Collectors.joining("\n"));
        String texto = titulo + " en DonaTrack" + (datos.parcial() ? " (el mes todavía no terminó)" : "")
                + ": los donantes con más misiones cumplidas.\n" + podio + "\n¡Gracias por sumar tu ayuda! #DonaTrack";
        enviar(new PodioDelRanking("ranking", datos.anio(), datos.mes(), titulo, podio, texto),
                "el podio del ranking " + datos.mes() + "/" + datos.anio());
    }

    /** "Ranking de noviembre 2026", o "Ranking parcial de diciembre 2026" si el mes todavía no cerró. */
    static String tituloRanking(RankingGenerado datos) {
        String mes = Month.of(datos.mes()).getDisplayName(TextStyle.FULL, ESPANOL);
        return (datos.parcial() ? "Ranking parcial de " : "Ranking de ") + mes + " " + datos.anio();
    }

    /** "1. Ana Pérez - 4 misiones" */
    static String lineaPodio(RankingGenerado.Puesto puesto) {
        int misiones = puesto.misionesCumplidas();
        return puesto.posicion() + ". " + puesto.nombre() + " - " + misiones + (misiones == 1 ? " misión" : " misiones");
    }

    private boolean apagada() {
        return webhookUrl == null || webhookUrl.isBlank();
    }

    /** Si n8n no responde se registra en el log y se sigue: lo que se difunde ya quedó guardado. */
    private void enviar(Object cuerpo, String queSeDifunde) {
        try {
            restClient.post()
                    .uri(webhookUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(cuerpo)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Se envió a n8n {} para difundir", queSeDifunde);
        } catch (RestClientException e) {
            log.warn("No se pudo enviar a n8n {}: {}", queSeDifunde, e.getMessage());
        }
    }
}
