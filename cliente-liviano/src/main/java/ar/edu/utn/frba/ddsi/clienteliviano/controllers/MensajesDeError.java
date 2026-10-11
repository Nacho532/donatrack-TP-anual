package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

public final class MensajesDeError {

    private MensajesDeError() {}

    // Muestra el motivo que devuelve el servicio en los 4xx, si viene como texto corto
    public static String delServicio(RestClientException e, String porDefecto) {
        if (e instanceof RestClientResponseException respuesta
                && (respuesta.getStatusCode().is4xxClientError() || respuesta.getStatusCode().value() == 503)) {
            String cuerpo = respuesta.getResponseBodyAsString().trim();
            if (!cuerpo.isEmpty() && !cuerpo.startsWith("{") && cuerpo.length() < 300) {
                return cuerpo;
            }
        }
        return porDefecto;
    }

}