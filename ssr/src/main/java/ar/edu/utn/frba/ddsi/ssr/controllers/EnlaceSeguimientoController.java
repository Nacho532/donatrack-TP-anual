package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.session.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

/**
 * Destino del enlace que llega en el aviso de inicio de ruta (E3; logística lo arma con
 * {@code logistica.seguimiento.base-url} + "/" + id de la ruta). El mismo enlace lo reciben donantes y entidades, así
 * que según quién lo abra lleva a su seguimiento: el donante a P16, la entidad a P23 y la persona administradora al
 * detalle de la ruta (P30). Sin sesión, va a ingresar. No muestra datos por sí mismo: la ruta solo sirve de referencia.
 */
@Controller
public class EnlaceSeguimientoController {

    @GetMapping("/seguimiento/rutas/{rutaId}")
    public String seguimiento(@PathVariable String rutaId, HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        SesionUsuario usuario = sesion == null ? null : (SesionUsuario) sesion.getAttribute(SesionUsuario.ATRIBUTO);
        if (usuario == null) {
            return "redirect:/ingresar";
        }
        return switch (usuario.rol()) {
            case "DONANTE" -> "redirect:/donante/seguimiento";
            case "ENTIDAD" -> "redirect:/entidad/seguimiento";
            case "ADMIN" -> "redirect:/admin/rutas/" + UriUtils.encodePathSegment(rutaId, StandardCharsets.UTF_8);
            default -> "redirect:/";
        };
    }
}
