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

    /**
     * Si el donante de la sesión es persona humana (lo deja DonanteEnSesion): el menú del donante muestra
     * Incentivos solo en ese caso, porque el sistema de incentivos es para personas humanas (TP, UI 7).
     */
    @ModelAttribute("donanteHumano")
    public boolean donanteHumano(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        return sesion != null && Boolean.TRUE.equals(sesion.getAttribute(ar.edu.utn.frba.ddsi.ssr.services.DonanteEnSesion.HUMANO));
    }

    @ModelAttribute("usuario")
    public SesionUsuario usuario(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false); // no crea sesiones para visitantes anónimos
        return sesion == null ? null : (SesionUsuario) sesion.getAttribute(SesionUsuario.ATRIBUTO);
    }
}
