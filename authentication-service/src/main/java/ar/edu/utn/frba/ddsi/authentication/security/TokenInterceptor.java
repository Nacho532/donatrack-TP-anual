package ar.edu.utn.frba.ddsi.authentication.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.security.KeyPair;
import java.util.List;
import java.util.Set;

/**
 * Verifica el JWT en los endpoints de auth que necesitan saber quién llama (cuentas internas y cambio de
 * contraseña). Es la misma idea que el TokenInterceptor de los otros servicios, pero auth no necesita pedir
 * el JWKS: verifica la firma con su propia clave pública (la del par con el que firma).
 *
 * <ol>
 *   <li>Sin "Authorization: Bearer ..." → 401.</li>
 *   <li>Firma inválida o token vencido → 401.</li>
 *   <li>Rol del token que no está en la regla → 403.</li>
 * </ol>
 */
@Component
public class TokenInterceptor implements HandlerInterceptor {

    /** Atributos de la request con el usuario (claim sub) y su rol. */
    public static final String USUARIO_ID = "usuarioId";
    public static final String ROL = "rol";

    private record Regla(String metodo, String ruta, Set<String> roles) {}

    private static final Set<String> SOLO_ADMIN = Set.of("ADMIN");
    private static final Set<String> CUALQUIER_ROL = Set.of("ADMIN", "DONANTE", "ENTIDAD", "CHOFER");

    private static final List<Regla> REGLAS = List.of(
            new Regla("GET", "/auth/cuentas-internas", SOLO_ADMIN),
            new Regla("POST", "/auth/cuentas-internas", SOLO_ADMIN),
            new Regla("DELETE", "/auth/cuentas-internas/*", SOLO_ADMIN),
            new Regla("PUT", "/auth/mi-cuenta/password", CUALQUIER_ROL)
    );

    private final AntPathMatcher rutas = new AntPathMatcher();
    private final JwtParser parser;

    public TokenInterceptor(KeyPair clavesRsa) {
        this.parser = Jwts.parser().verifyWith(clavesRsa.getPublic()).build();
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        Regla regla = reglaPara(request);
        if (regla == null) {
            return true;
        }
        String encabezado = request.getHeader("Authorization");
        if (encabezado == null || !encabezado.startsWith("Bearer ")) {
            return rechazar(response, 401, "NO_AUTENTICADO", "Falta el token de acceso.");
        }
        Claims claims;
        try {
            claims = parser.parseSignedClaims(encabezado.substring(7)).getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return rechazar(response, 401, "TOKEN_INVALIDO", "El token no es válido o está vencido.");
        }
        String rol = claims.get("rol", String.class);
        if (rol == null || !regla.roles().contains(rol)) {
            return rechazar(response, 403, "SIN_PERMISO", "No tenés permiso para realizar esta acción.");
        }
        request.setAttribute(USUARIO_ID, claims.getSubject());
        request.setAttribute(ROL, rol);
        return true;
    }

    private Regla reglaPara(HttpServletRequest request) {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        return REGLAS.stream()
                .filter(r -> r.metodo().equalsIgnoreCase(request.getMethod()) && rutas.match(r.ruta(), ruta))
                .findFirst()
                .orElse(null);
    }

    /** Mismo formato que los errores de este servicio: {codigo, mensaje}. */
    private boolean rechazar(HttpServletResponse response, int estado, String codigo, String mensaje) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"codigo\":\"" + codigo + "\",\"mensaje\":\"" + mensaje + "\"}");
        return false;
    }
}
