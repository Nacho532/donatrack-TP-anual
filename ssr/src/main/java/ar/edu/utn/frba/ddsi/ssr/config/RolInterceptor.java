package ar.edu.utn.frba.ddsi.ssr.config;

import ar.edu.utn.frba.ddsi.ssr.session.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Control de acceso por rol para todas las áreas privadas del SSR.
 *
 * <p>Cada prefijo de ruta tiene los roles que pueden entrar. Si la ruta no figura, es pública.
 * Sin sesión se redirige a /ingresar; con sesión pero sin el rol, se responde 403.
 * Para sumar un área nueva (o una pantalla compartida por varios roles) alcanza con agregar
 * una entrada a {@link #ROLES_POR_RUTA}.</p>
 */
@Component
public class RolInterceptor implements HandlerInterceptor {

    private static final Map<String, Set<String>> ROLES_POR_RUTA = Map.of(
            "/admin", Set.of("ADMIN"),
            "/donante", Set.of("DONANTE"),
            "/entidad", Set.of("ENTIDAD"),
            "/chofer", Set.of("CHOFER")
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        Set<String> rolesPermitidos = rolesPermitidos(ruta);
        if (rolesPermitidos == null) {
            return true;
        }

        SesionUsuario usuario = usuarioEnSesion(request);
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/ingresar?motivo=sesion");
            return false;
        }
        if (!rolesPermitidos.contains(usuario.rol())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }

    /** Roles del prefijo que corresponde a la ruta ("/admin" cubre "/admin" y "/admin/..."), o null si es pública. */
    private Set<String> rolesPermitidos(String ruta) {
        return ROLES_POR_RUTA.entrySet().stream()
                .filter(e -> ruta.equals(e.getKey()) || ruta.startsWith(e.getKey() + "/"))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    private SesionUsuario usuarioEnSesion(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        return sesion == null ? null : (SesionUsuario) sesion.getAttribute(SesionUsuario.ATRIBUTO);
    }
}
