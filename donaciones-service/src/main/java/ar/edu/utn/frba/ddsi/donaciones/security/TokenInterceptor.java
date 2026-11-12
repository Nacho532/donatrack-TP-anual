package ar.edu.utn.frba.ddsi.donaciones.security;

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
 * quedan como hasta ahora.
 */
@Component
public class TokenInterceptor implements HandlerInterceptor {

    /** Atributo de la request con el id del usuario (claim sub), para chequeos de dueño. */
    public static final String USUARIO_ID = "usuarioId";

    /** Atributo de la request con el rol del token, para chequeos de dueño que dependen del rol. */
    public static final String ROL = "rol";

    private record Regla(String metodo, String ruta, Set<String> roles) {}

    private static final Set<String> SOLO_ADMIN = Set.of("ADMIN");

    /**
     * Rutas protegidas. "/**" cubre la ruta y todo lo que cuelga de ella
     * (/categorias, /categorias/5, /categorias/5/subcategorias/2...).
     * Los GET de categorías no tienen regla: los usan los formularios de donantes y entidades.
     */
    private static final List<Regla> REGLAS = List.of(
            new Regla("POST", "/donaciones-service/donantes/importaciones", SOLO_ADMIN),
            new Regla("GET", "/donaciones-service/donantes/importaciones/*", SOLO_ADMIN), // estado de una importación (F06)
            // Alta de donantes en el depósito y búsqueda (muestran datos personales)
            new Regla("POST", "/donaciones-service/donantes/deposito", SOLO_ADMIN),
            new Regla("GET", "/donaciones-service/donantes/buscar", SOLO_ADMIN),
            // El donante de la cuenta que inició sesión (panel del donante, P10) y un donante por id: la persona
            // administradora o el propio donante (DonantesController lo verifica). Borrar un perfil: solo ADMIN.
            new Regla("GET", "/donaciones-service/donantes/mi-perfil", Set.of("DONANTE")),
            // Mi perfil (P18): el donante ve y cambia el suyo sin mandar ids; editar por id queda para ADMIN
            new Regla("GET", "/donaciones-service/donantes/mi-perfil/datos", Set.of("DONANTE")),
            new Regla("PUT", "/donaciones-service/donantes/mi-perfil", Set.of("DONANTE")),
            new Regla("POST", "/donaciones-service/donantes/mi-perfil/verificacion/**", Set.of("DONANTE")), // F21
            new Regla("PUT", "/donaciones-service/donantes/*", SOLO_ADMIN),
            new Regla("GET", "/donaciones-service/donantes/*", Set.of("ADMIN", "DONANTE")),
            new Regla("DELETE", "/donaciones-service/donantes/*", SOLO_ADMIN),
            // Registro de una donación recibida en el depósito: la carga la persona administradora
            new Regla("POST", "/donaciones-service/donaciones", SOLO_ADMIN),
            // Consulta de las donaciones y baja de una en depósito (P27). El PATCH queda sin regla: lo usa
            // logistica-service, que llama sin token de usuario.
            // El donante también, pero solo las suyas (DonacionesController fuerza su donanteId, P11).
            new Regla("GET", "/donaciones-service/donaciones", Set.of("ADMIN", "DONANTE")),
            // Una donación con su historial (P12): ADMIN o el donante dueño (DonacionesController lo verifica)
            new Regla("GET", "/donaciones-service/donaciones/*", Set.of("ADMIN", "DONANTE")),
            new Regla("POST", "/donaciones-service/donaciones/*/baja", SOLO_ADMIN),
            // Asignación de donaciones a necesidades (P28): rankings, confirmación y ejecución a demanda
            new Regla("GET", "/donaciones-service/donaciones/*/asignaciones", SOLO_ADMIN),
            new Regla("POST", "/donaciones-service/donaciones/*/asignaciones", SOLO_ADMIN),
            new Regla("PUT", "/donaciones-service/donaciones/*/asignaciones/*", SOLO_ADMIN),
            new Regla("POST", "/donaciones-service/asignaciones-masivas", SOLO_ADMIN),
            // Necesidades de una entidad (P20): la propia entidad o la persona administradora. Que la entidad
            // sea la del token lo verifica NecesidadController.
            new Regla("POST", "/donaciones-service/entidades-beneficiarias/*/necesidades/**", Set.of("ENTIDAD", "ADMIN")),
            new Regla("PUT", "/donaciones-service/entidades-beneficiarias/*/necesidades/**", Set.of("ENTIDAD", "ADMIN")),
            new Regla("DELETE", "/donaciones-service/entidades-beneficiarias/*/necesidades/**", Set.of("ENTIDAD", "ADMIN")),
            // La entidad de la cuenta que inició sesión (panel de la entidad, P19)
            new Regla("GET", "/donaciones-service/entidades-beneficiarias/mi-entidad", Set.of("ENTIDAD")),
            // Mi perfil de la entidad (P18): la propia entidad, sin mandar ids (va antes de PUT /entidades-beneficiarias/*)
            new Regla("PUT", "/donaciones-service/entidades-beneficiarias/mi-entidad", Set.of("ENTIDAD")),
            // Gestión de entidades beneficiarias (editar, ubicar, dar de baja). El alta es el registro público.
            new Regla("PUT", "/donaciones-service/entidades-beneficiarias/*", SOLO_ADMIN),
            new Regla("DELETE", "/donaciones-service/entidades-beneficiarias/*", SOLO_ADMIN),
            // Categorías y subcategorías: solo la persona administradora las crea, edita o elimina
            // Web service GraphQL (E6): consultas con filtros y selección de campos, solo la persona administradora
            new Regla("POST", "/donaciones-service/graphql", SOLO_ADMIN),
            new Regla("GET", "/donaciones-service/graphql", SOLO_ADMIN),
            new Regla("GET", "/donaciones-service/administradores/**", SOLO_ADMIN),
            new Regla("POST", "/donaciones-service/administradores/**", SOLO_ADMIN),
            new Regla("DELETE", "/donaciones-service/administradores/**", SOLO_ADMIN),
            new Regla("POST", "/donaciones-service/categorias/**", SOLO_ADMIN),
            new Regla("PUT", "/donaciones-service/categorias/**", SOLO_ADMIN),
            new Regla("DELETE", "/donaciones-service/categorias/**", SOLO_ADMIN)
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

    /** Mismo formato que el resto de los errores del servicio: {errorCode, message}. */
    private boolean rechazar(HttpServletResponse response, int estado, String codigo, String mensaje) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"errorCode\":\"" + codigo + "\",\"message\":\"" + mensaje + "\"}");
        return false;
    }
}
