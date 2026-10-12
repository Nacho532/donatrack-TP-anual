package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class UsuarioEnVistas {

    // Disponible en todos los templates como ${usuario}; null si no hay sesión
    @ModelAttribute("usuario")
    public SesionUsuario usuario(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);
    }
}
