package ar.edu.utn.frba.ddsi.ssr.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registra el control de acceso por rol en todas las rutas, salvo los recursos estáticos y las fotos.
 * Ver una foto es público (la portada y la galería se ven sin iniciar sesión); subirlas solo se puede desde
 * pantallas con rol, que sí pasan por el interceptor.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final RolInterceptor rolInterceptor;

    public WebConfig(RolInterceptor rolInterceptor) {
        this.rolInterceptor = rolInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rolInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/css/**", "/js/**", "/fonts/**", "/img/**", "/vendor/**", "/fotos/**", "/error");
    }
}
