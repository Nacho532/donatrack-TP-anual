package ar.edu.utn.frba.ddsi.notificaciones.security;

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
 * Verifica el JWT de authentication-service y el rol en las rutas protegidas (la misma clase que en los otros
 * servicios, con sus propias reglas).
 *
 * <ol>
 *   <li>Sin "Authorization: Bearer ..." → 401.</li>
 *   <li>Firma inválida (o token vencido), verificada con la clave pública de auth → 401.</li>
 *   <li>Rol del token que no está en la regla → 403.</li>
 * </ol>
 *
 * <p>Los servicios de dominio se integran con notificaciones por RabbitMQ, no por HTTP: los endpoints HTTP quedan
 * para la persona administradora (consultas y envíos manuales) y para la bandeja de cada usuario
 * ({@code /notificaciones/mias}, que devuelve solo lo de la cuenta del token).</p>
 */
@Component
public class TokenInterceptor implements HandlerInterceptor {

  /** Atributos de la request con el usuario (claim sub) y su rol, para la bandeja. */
  public static final String USUARIO_ID = "usuarioId";
  public static final String ROL = "rol";

  private record Regla(String metodo, String ruta, Set<String> roles) {}

  private static final Set<String> SOLO_ADMIN = Set.of("ADMIN");

  /** La primera regla que coincide gana: /mias va antes que /{id}. */
  private static final List<Regla> REGLAS = List.of(
      new Regla("GET", "/api/v1/notificaciones/mias", Set.of("DONANTE", "ENTIDAD")),
      new Regla("GET", "/api/v1/notificaciones", SOLO_ADMIN),
      new Regla("GET", "/api/v1/notificaciones/*", SOLO_ADMIN),
      new Regla("POST", "/api/v1/notificaciones", SOLO_ADMIN),
      new Regla("GET", "/api/v1/destinatarios/**", SOLO_ADMIN),
      new Regla("PUT", "/api/v1/destinatarios/**", SOLO_ADMIN)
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
