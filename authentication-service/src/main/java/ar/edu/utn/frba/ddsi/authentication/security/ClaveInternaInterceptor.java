package ar.edu.utn.frba.ddsi.authentication.security;

import ar.edu.utn.frba.ddsi.authentication.exceptions.AccesoDenegadoException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Protege los endpoints internos (los que solo llama otro servicio, como la baja de la compensación).
 * Quien llama tiene que mandar el header {@value #HEADER} con la clave compartida entre servicios.
 * Si la clave no está configurada, se rechaza todo (falla cerrado).
 */
@Component
public class ClaveInternaInterceptor implements HandlerInterceptor {

    public static final String HEADER = "X-Clave-Interna";

    private final byte[] claveEsperada;

    public ClaveInternaInterceptor(@Value("${auth.clave-interna:}") String claveInterna) {
        this.claveEsperada = claveInterna.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String recibida = request.getHeader(HEADER);
        if (claveEsperada.length == 0 || recibida == null
                // Comparación en tiempo constante: no revela cuántos caracteres coinciden
                || !MessageDigest.isEqual(claveEsperada, recibida.getBytes(StandardCharsets.UTF_8))) {
            throw new AccesoDenegadoException();
        }
        return true;
    }
}
