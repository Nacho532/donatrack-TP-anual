package ar.edu.utn.frba.ddsi.ssr.config;

import ar.edu.utn.frba.ddsi.ssr.session.SesionUsuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;

/**
 * Agrega "Authorization: Bearer {token}" a las llamadas a los servicios cuando quien navega
 * inició sesión. El token sale de la sesión HTTP del SSR: nunca pasa por el navegador.
 * Sin sesión (por ejemplo, en el registro) la llamada sale sin token.
 */
@Component
public class TokenSesionInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        SesionUsuario usuario = usuarioActual();
        if (usuario != null && request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION) == null) {
            request.getHeaders().setBearerAuth(usuario.token());
        }
        return execution.execute(request, body);
    }

    private SesionUsuario usuarioActual() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes atributos)) {
            return null;
        }
        HttpSession sesion = atributos.getRequest().getSession(false);
        return sesion == null ? null : (SesionUsuario) sesion.getAttribute(SesionUsuario.ATRIBUTO);
    }
}
