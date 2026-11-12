package ar.edu.utn.frba.ddsi.donaciones.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/**
 * Endpoints internos entre servicios, que no llama una persona con sesión sino otro servicio: no tienen token, así que
 * exigen el header X-Clave-Interna con la clave compartida (servicios.clave-interna, variable CLAVE_INTERNA_SERVICIOS).
 * Es el mismo esquema que el DELETE interno de authentication-service. Sin la clave o con otra → 403; si la clave no
 * está configurada, se rechaza toda llamada.
 *
 * <p>Acá: PATCH /donaciones-service/donaciones/*, que usa logistica-service (cambios de estado de una donación: lista para entregar, en traslado, entregada, fallida, de vuelta en el depósito).</p>
 */
@Component
public class ClaveInternaInterceptor implements HandlerInterceptor {

    public static final String HEADER = "X-Clave-Interna";

    private record Interna(String metodo, String ruta) {}

    private static final List<Interna> INTERNAS = List.of(new Interna("PATCH", "/donaciones-service/donaciones/*"));

    private final AntPathMatcher rutas = new AntPathMatcher();
    private final byte[] claveEsperada;

    public ClaveInternaInterceptor(@Value("${servicios.clave-interna:}") String clave) {
        this.claveEsperada = clave.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        boolean esInterna = INTERNAS.stream()
                .anyMatch(i -> i.metodo().equalsIgnoreCase(request.getMethod()) && rutas.match(i.ruta(), ruta));
        if (!esInterna) {
            return true;
        }
        String recibida = request.getHeader(HEADER);
        if (claveEsperada.length == 0 || recibida == null
                // Comparación en tiempo constante: no revela cuántos caracteres coinciden
                || !MessageDigest.isEqual(claveEsperada, recibida.getBytes(StandardCharsets.UTF_8))) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"codigo\":\"SOLO_INTERNO\",\"mensaje\":\"Este endpoint es de uso interno entre servicios.\"}");
            return false;
        }
        return true;
    }
}
