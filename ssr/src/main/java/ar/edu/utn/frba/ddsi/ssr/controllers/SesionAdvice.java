package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.session.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Deja la sesión del usuario disponible en todas las vistas como ${usuario} (null si no inició sesión).
 * Hace falta porque Thymeleaf 3.1 ya no permite leer la sesión directamente desde las plantillas.
 */
@ControllerAdvice
public class SesionAdvice {

    @ModelAttribute("usuario")
    public SesionUsuario usuario(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false); // no crea sesiones para visitantes anónimos
        return sesion == null ? null : (SesionUsuario) sesion.getAttribute(SesionUsuario.ATRIBUTO);
    }
}
