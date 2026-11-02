package ar.edu.utn.frba.ddsi.incentivos.security;

import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.LocatorAdapter;
import io.jsonwebtoken.security.Jwk;
import io.jsonwebtoken.security.JwkSet;
import io.jsonwebtoken.security.Jwks;
import io.jsonwebtoken.security.SecurityException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.security.Key;
import java.util.HashMap;
import java.util.Map;

/**
 * Claves públicas de authentication-service, descargadas de su JWKS (GET /.well-known/jwks.json).
 *
 * <p>Se descargan la primera vez y se guardan en memoria: verificar un token no le pregunta nada a auth.
 * Si llega un token con un kid desconocido (auth se reinició y generó otro par de claves), se vuelven
 * a descargar una vez.</p>
 *
 * <p>Es la misma clase que en donaciones-service y logistica-service: cada microservicio verifica los
 * tokens por su cuenta.</p>
 */
@Component
public class ClavesPublicasAuth extends LocatorAdapter<Key> {

    private final RestClient restClient = RestClient.create();
    private final String jwksUrl;
    private volatile Map<String, Key> claves = Map.of();

    public ClavesPublicasAuth(@Value("${auth.jwks-url}") String jwksUrl) {
        this.jwksUrl = jwksUrl;
    }

    /** jjwt lo llama con el encabezado del token para saber con qué clave verificar la firma. */
    @Override
    protected Key locate(JwsHeader header) {
        String kid = header.getKeyId();
        if (kid == null) {
            throw new SecurityException("El token no indica con qué clave fue firmado.");
        }
        Key clave = claves.get(kid);
        if (clave == null) {
            recargar();
            clave = claves.get(kid);
        }
        if (clave == null) {
            throw new SecurityException("El token fue firmado con una clave desconocida.");
        }
        return clave;
    }

    private synchronized void recargar() {
        String json = restClient.get().uri(jwksUrl).retrieve().body(String.class);
        JwkSet jwks = Jwks.setParser().build().parse(json);
        Map<String, Key> nuevas = new HashMap<>();
        for (Jwk<?> jwk : jwks.getKeys()) {
            nuevas.put(jwk.getId(), jwk.toKey());
        }
        claves = nuevas;
    }
}
