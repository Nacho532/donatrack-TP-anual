package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.Rol;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.SesionUsuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class SesionUsuarioService {

    private static final String ATRIBUTO_SESION = "sesionUsuario";

    public SesionUsuario actual() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        HttpSession session = attrs.getRequest().getSession(false);
        if (session == null) {
            return null;
        }
        return (SesionUsuario) session.getAttribute(ATRIBUTO_SESION);
    }

    public Long usuarioId() {
        SesionUsuario sesion = actual();
        return sesion == null ? null : sesion.usuarioId();
    }

    public Rol rol() {
        SesionUsuario sesion = actual();
        return sesion == null ? null : sesion.rol();
    }
}
