package ar.edu.utn.frba.ddsi.ssr.clients;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClientResponseException;

/**
 * Saca el mensaje legible de una respuesta de error. Cada servicio lo manda distinto:
 * auth como {"mensaje"}, donaciones como {"message"} o como texto plano.
 */
final class MensajeDeError {

    private static final String GENERICO = "Revisá los datos e intentá de nuevo.";

    private MensajeDeError() {
    }

    static String de(RestClientResponseException e) {
        MediaType tipo = e.getResponseHeaders() == null ? null : e.getResponseHeaders().getContentType();
        try {
            if (tipo != null && MediaType.APPLICATION_JSON.isCompatibleWith(tipo)) {
                Cuerpo cuerpo = e.getResponseBodyAs(Cuerpo.class);
                if (cuerpo != null && cuerpo.mensaje() != null) return cuerpo.mensaje();
                if (cuerpo != null && cuerpo.message() != null) return cuerpo.message();
                return GENERICO;
            }
        } catch (RuntimeException ignorada) {
            return GENERICO;
        }
        String texto = e.getResponseBodyAsString();
        return texto.isBlank() ? GENERICO : texto;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Cuerpo(String mensaje, String message) {
    }
}
