package ar.edu.utn.frba.ddsi.authentication.security;

import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.RsaPublicJwk;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.util.Date;

/** JWT firmado con RS256: se firma con la clave privada y se verifica con la pública publicada en el JWKS. */
@Service
public class JwtTokenService implements TokenService {

    private final PrivateKey clavePrivada;
    private final String kid;
    private final long expiracionMs;

    public JwtTokenService(KeyPair clavesRsa, RsaPublicJwk jwkPublica,
                           @Value("${jwt.expiration}") long expiracionMs) {
        this.clavePrivada = clavesRsa.getPrivate();
        this.kid = jwkPublica.getId();
        this.expiracionMs = expiracionMs;
    }

    @Override
    public String generar(Usuario usuario) {
        Date ahora = new Date();
        return Jwts.builder()
                .header().keyId(kid).and()
                .subject(usuario.getId().toString())
                .claim("rol", usuario.getRol().name())
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionMs))
                .signWith(clavePrivada, Jwts.SIG.RS256)
                .compact();
    }
}
