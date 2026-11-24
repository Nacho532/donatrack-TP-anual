package ar.edu.utn.frba.ddsi.logistica.security;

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
 * Para proteger otro endpoint alcanza con sumar una {@link Regla}. Las rutas que no tienen regla
 * quedan como hasta ahora. Es la misma clase que en donaciones-service, con sus propias reglas.
 */
@Component
public class TokenInterceptor implements HandlerInterceptor {

    /** Atributo de la request con el id del usuario (claim sub), para chequeos de dueño. */
    public static final String USUARIO_ID = "usuarioId";

    /** Atributo de la request con el rol del token, para el chequeo de dueño de las entidades ({@link AccesoEntidad}). */
    public static final String ROL = "rol";

    private record Regla(String metodo, String ruta, Set<String> roles) {}

    private static final Set<String> SOLO_ADMIN = Set.of("ADMIN");

    /**
     * Rutas protegidas. "*" es un solo segmento (/camiones/{id}) y "/**" cubre todo lo que cuelga de la ruta.
     * El reporte de ubicación (POST /camiones/{id}/ubicaciones) no tiene regla: lo envía el GPS del camión,
     * no una persona con sesión.
     */
    private static final List<Regla> REGLAS = List.of(
            // Gestión de la flota: solo la persona administradora
            new Regla("GET", "/logistica-service/camiones", SOLO_ADMIN),
            new Regla("GET", "/logistica-service/camiones/*", SOLO_ADMIN),
            new Regla("POST", "/logistica-service/camiones", SOLO_ADMIN),
            new Regla("PUT", "/logistica-service/camiones/*", SOLO_ADMIN),
            new Regla("DELETE", "/logistica-service/camiones/*", SOLO_ADMIN),
            new Regla("PATCH", "/logistica-service/camiones/*/estado", SOLO_ADMIN),
            // Rutas y revisión de entregas no recibidas (P30). El detalle de una ruta también lo usa el chofer.
            new Regla("GET", "/logistica-service/rutas", SOLO_ADMIN),
            // Las del chofer de la sesión (P36): antes de /rutas/*, que también coincidiría con /rutas/mias
            new Regla("GET", "/logistica-service/rutas/mias", Set.of("CHOFER")),
            new Regla("GET", "/logistica-service/rutas/mias/activas", Set.of("CHOFER")),
            new Regla("GET", "/logistica-service/rutas/*", Set.of("ADMIN", "CHOFER")),
            // Iniciar y finalizar: el chofer (solo las suyas, AccesoChofer) o la persona administradora
            new Regla("PATCH", "/logistica-service/rutas/*", Set.of("ADMIN", "CHOFER")),
            new Regla("PATCH", "/logistica-service/rutas/*/finalizar", Set.of("ADMIN", "CHOFER")),
            new Regla("PUT", "/logistica-service/rutas/*/chofer", SOLO_ADMIN),
            new Regla("POST", "/logistica-service/plan-route/planificar", SOLO_ADMIN),
            new Regla("GET", "/logistica-service/donaciones", SOLO_ADMIN),
            new Regla("POST", "/logistica-service/donaciones/*/replanificar", SOLO_ADMIN),
            new Regla("POST", "/logistica-service/donaciones/*/devolver-al-deposito", SOLO_ADMIN),
            // Lo de una entidad beneficiaria (panel de la entidad, P19): la entidad o la persona administradora
            new Regla("GET", "/logistica-service/donaciones/entidades/*/pendientes", Set.of("ENTIDAD", "ADMIN")),
            new Regla("GET", "/logistica-service/entregas/entidades/*", Set.of("ENTIDAD", "ADMIN")),
            new Regla("GET", "/logistica-service/entregas/donaciones/*", Set.of("DONANTE", "ADMIN")), // trazabilidad (P12)
            new Regla("GET", "/logistica-service/rutas/entidades/*/activas", Set.of("ENTIDAD", "ADMIN")), // seguimiento (P23)
            new Regla("GET", "/logistica-service/rutas/donantes/*/activas", Set.of("DONANTE", "ADMIN")), // panel del donante (P10)
            // Una entrega: verla y confirmar la recepción o informar que no llegó (P22). La entidad, solo las suyas.
            new Regla("GET", "/logistica-service/entregas/*", Set.of("ENTIDAD", "ADMIN", "CHOFER")),
            new Regla("PATCH", "/logistica-service/entregas/*", Set.of("ENTIDAD", "ADMIN", "CHOFER")) // el chofer, solo entrega fallida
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
        try {
            claims = parser.parseSignedClaims(encabezado.substring(7)).getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return rechazar(response, 401, "TOKEN_INVALIDO", "El token no es válido o está vencido.");
        } catch (RestClientException e) {
            return rechazar(response, 503, "AUTH_NO_DISPONIBLE", "No se pudo obtener la clave pública de autenticación.");
        }

        if (!regla.roles().contains(claims.get("rol", String.class))) {
            return rechazar(response, 403, "SIN_PERMISO", "No tenés permiso para realizar esta acción.");
        }
        request.setAttribute(USUARIO_ID, claims.getSubject());
        request.setAttribute(ROL, claims.get("rol", String.class));
        return true;
    }

    private Regla reglaPara(HttpServletRequest request) {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        return REGLAS.stream()
                .filter(r -> r.metodo().equalsIgnoreCase(request.getMethod()) && rutas.match(r.ruta(), ruta))
                .findFirst()
                .orElse(null);
    }

    /** Mismo formato que donaciones-service: {errorCode, message}. */
    private boolean rechazar(HttpServletResponse response, int estado, String codigo, String mensaje) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"errorCode\":\"" + codigo + "\",\"message\":\"" + mensaje + "\"}");
        return false;
    }
}
