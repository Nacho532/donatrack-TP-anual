package ar.edu.utn.frba.ddsi.authentication.config;

import ar.edu.utn.frba.ddsi.authentication.security.ClaveInternaInterceptor;
import ar.edu.utn.frba.ddsi.authentication.security.TokenInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Dos protecciones distintas, en rutas que no se pisan:
 * <ul>
 *   <li>/auth/usuarios/**: endpoints internos entre servicios, con la clave compartida (X-Clave-Interna).</li>
 *   <li>/auth/cuentas-internas/** y /auth/mi-cuenta/**: los usa una persona con sesión, con su JWT.</li>
 * </ul>
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final ClaveInternaInterceptor claveInternaInterceptor;
    private final TokenInterceptor tokenInterceptor;

    public WebConfig(ClaveInternaInterceptor claveInternaInterceptor, TokenInterceptor tokenInterceptor) {
        this.claveInternaInterceptor = claveInternaInterceptor;
        this.tokenInterceptor = tokenInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(claveInternaInterceptor).addPathPatterns("/auth/usuarios/**");
        registry.addInterceptor(tokenInterceptor).addPathPatterns("/auth/cuentas-internas/**", "/auth/mi-cuenta/**");
    }
}
