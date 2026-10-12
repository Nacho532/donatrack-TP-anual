package ar.edu.utn.frba.ddsi.clienteliviano.config;

import ar.edu.utn.frba.ddsi.clienteliviano.controllers.AuthController;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.Rol;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
public class AutorizacionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        Rol requerido = rolRequerido(ruta);
        if (requerido == null) {
            return true;    // ruta pública
        }

        HttpSession session = request.getSession(false);
        SesionUsuario sesion = session == null ? null : (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);

        if (sesion == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return false;
        }
        if (sesion.rol() != requerido) {

            response.sendRedirect(request.getContextPath() + AuthController.panelSegunRol(sesion.rol()));
            return false;
        }
        return true;
    }

    private Rol rolRequerido(String ruta) {
        if (ruta.startsWith("/admin") || ruta.startsWith("/tracking/datos/admin")) return Rol.ADMINISTRADOR;
        if (ruta.startsWith("/entidad") || ruta.startsWith("/tracking/datos/entidad")) return Rol.ENTIDAD;
        if (ruta.startsWith("/donante") || ruta.startsWith("/logistica") || ruta.startsWith("/tracking/datos/donante")) return Rol.DONANTE;
        return null;
    }
}
