package ar.edu.utn.frba.ddsi.donaciones.config;

import ar.edu.utn.frba.ddsi.donaciones.security.ClaveInternaInterceptor;
import ar.edu.utn.frba.ddsi.donaciones.security.TokenInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registra la clave interna (llamadas entre servicios) y la verificación del token; cada interceptor decide qué rutas protege. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final TokenInterceptor tokenInterceptor;
    private final ClaveInternaInterceptor claveInternaInterceptor;

    public WebConfig(TokenInterceptor tokenInterceptor, ClaveInternaInterceptor claveInternaInterceptor) {
        this.tokenInterceptor = tokenInterceptor;
        this.claveInternaInterceptor = claveInternaInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(claveInternaInterceptor); // endpoints entre servicios (sin token)
        registry.addInterceptor(tokenInterceptor);
    }
}
