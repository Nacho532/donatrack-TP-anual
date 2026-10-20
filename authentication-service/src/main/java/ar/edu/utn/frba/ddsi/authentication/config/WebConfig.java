package ar.edu.utn.frba.ddsi.authentication.config;

import ar.edu.utn.frba.ddsi.authentication.security.ClaveInternaInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registra la verificación de la clave interna solo en las rutas que llaman otros servicios. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final ClaveInternaInterceptor claveInternaInterceptor;

    public WebConfig(ClaveInternaInterceptor claveInternaInterceptor) {
        this.claveInternaInterceptor = claveInternaInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(claveInternaInterceptor).addPathPatterns("/auth/usuarios/**");
    }
}
