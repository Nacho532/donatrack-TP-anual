package ar.edu.utn.frba.ddsi.authentication.controllers;

import io.jsonwebtoken.security.RsaPublicJwk;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Publica la clave pública para que los demás servicios verifiquen los tokens localmente. */
@RestController
public class JwksController {

    private final Map<String, Object> jwks;

    public JwksController(RsaPublicJwk jwkPublica) {
        this.jwks = Map.of("keys", List.of(new LinkedHashMap<>(jwkPublica)));
    }

    @GetMapping("/.well-known/jwks.json")
    public Map<String, Object> jwks() {
        return jwks;
    }
}
