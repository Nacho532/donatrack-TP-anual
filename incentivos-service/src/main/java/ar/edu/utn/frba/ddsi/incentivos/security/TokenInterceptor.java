package ar.edu.utn.frba.ddsi.incentivos.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * Verifica el JWT de authentication-service y el rol en las rutas protegidas.
 *
 * <ol>
 *   <li>Sin "Authorization: Bearer ..." → 401.</li>
 *   <li>Firma inválida (o token vencido), verificada con la clave pública de auth → 401.</li>
 *   <li>Rol del token que no está en la regla → 403.</li>
 * </ol>
 * Las rutas sin regla son públicas: el perfil público del donante (categoría e insignias visibles) y el
 * podio del último ranking, que se muestran sin sesión. Es la misma clase que en los otros servicios,
 * con sus propias reglas.
 */
@Component
public class TokenInterceptor implements HandlerInterceptor {

    /** Atributo de la request con el id del usuario (claim sub), para chequeos de dueño. */
    public static final String USUARIO_ID = "usuarioId";

    private record Regla(String metodo, String ruta, Set<String> roles) {}

    private static final Set<String> SOLO_ADMIN = Set.of("ADMIN");
    private static final Set<String> DONANTE_O_ADMIN = Set.of("DONANTE", "ADMIN");
    private static final Set<String> SOLO_DONANTE = Set.of("DONANTE");

    /** "*" es un solo segmento (/donantes/{id}). */
    private static final List<Regla> REGLAS = List.of(
            // Sección de incentivos del donante (la persona administradora también puede consultarla)
            new Regla("GET", "/incentives-service/donantes/*/misiones", DONANTE_O_ADMIN),
            new Regla("GET", "/incentives-service/donantes/*/insignias", DONANTE_O_ADMIN),
            new Regla("GET", "/incentives-service/donantes/*/metricas", DONANTE_O_ADMIN),
            // Mostrar u ocultar una insignia: solo el propio donante
            new Regla("PATCH", "/incentives-service/donantes/*/insignias/*", SOLO_DONANTE),
            // Información agregada y rankings: persona administradora
            new Regla("GET", "/incentives-service/metricas", SOLO_ADMIN),
            new Regla("GET", "/incentives-service/rankings", SOLO_ADMIN),
            new Regla("GET", "/incentives-service/rankings/*/*", SOLO_ADMIN),
            new Regla("POST", "/incentives-service/rankings/*/*", SOLO_ADMIN)
    );

    private final AntPathMatcher rutas = new AntPathMatcher();
    private final JwtParser parser;

    public TokenInterceptor(ClavesPublicasAuth clavesPublicas) {
        this.parser = Jwts.parser().keyLocator(clavesPublicas).build();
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
        String rol;
        try {
            claims = parser.parseSignedClaims(encabezado.substring(7)).getPayload();
            rol = claims.get("rol", String.class);
        } catch (JwtException | IllegalArgumentException e) {
            return rechazar(response, 401, "TOKEN_INVALIDO", "El token no es válido o está vencido.");
        } catch (RestClientException e) {
            return rechazar(response, 503, "AUTH_NO_DISPONIBLE", "No se pudo obtener la clave pública de autenticación.");
        }

        if (rol == null || !regla.roles().contains(rol)) {
            return rechazar(response, 403, "SIN_PERMISO", "No tenés permiso para realizar esta acción.");
        }
        request.setAttribute(USUARIO_ID, claims.getSubject());
        return true;
    }

    private Regla reglaPara(HttpServletRequest request) {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        return REGLAS.stream()
                .filter(r -> r.metodo().equalsIgnoreCase(request.getMethod()) && rutas.match(r.ruta(), ruta))
                .findFirst()
                .orElse(null);
    }

    /** Mismo formato que los otros servicios: {errorCode, message}. */
    private boolean rechazar(HttpServletResponse response, int estado, String codigo, String mensaje) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"errorCode\":\"" + codigo + "\",\"message\":\"" + mensaje + "\"}");
        return false;
    }
}
