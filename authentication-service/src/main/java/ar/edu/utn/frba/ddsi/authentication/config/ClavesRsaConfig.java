package ar.edu.utn.frba.ddsi.authentication.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Jwks;
import io.jsonwebtoken.security.RsaPublicJwk;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.KeyPair;
import java.security.interfaces.RSAPublicKey;

/**
 * Par de claves RSA para firmar los tokens (RS256).
 * Se genera en memoria al arrancar: la privada nunca se guarda y la pública se publica en el JWKS.
 */
@Configuration
public class ClavesRsaConfig {

    @Bean
    public KeyPair clavesRsa() {
        return Jwts.SIG.RS256.keyPair().build();
    }

    /** Clave pública en formato JWK. Su id (kid) se calcula a partir de la propia clave (thumbprint). */
    @Bean
    public RsaPublicJwk jwkPublica(KeyPair clavesRsa) {
        return Jwks.builder()
                .key((RSAPublicKey) clavesRsa.getPublic())
                .algorithm("RS256")
                .publicKeyUse("sig")
                .idFromThumbprint()
                .build();
    }
}
