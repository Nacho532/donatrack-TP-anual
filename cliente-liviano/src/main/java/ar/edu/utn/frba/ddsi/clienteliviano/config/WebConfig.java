package ar.edu.utn.frba.ddsi.clienteliviano.config;

import ar.edu.utn.frba.ddsi.clienteliviano.services.AlmacenFotosService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AlmacenFotosService almacenFotosService;
    private final AutorizacionInterceptor autorizacionInterceptor;


    public WebConfig(AlmacenFotosService almacenFotosService, AutorizacionInterceptor autorizacionInterceptor) {
        this.almacenFotosService = almacenFotosService;
        this.autorizacionInterceptor = autorizacionInterceptor;
    }

    // Sirve las fotos de evidencia guardadas por AlmacenFotosService
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // toUri() sólo agrega la "/" final si el directorio ya existe, y Spring la necesita
        String ubicacion = almacenFotosService.getDirectorio().toUri().toString();
        if (!ubicacion.endsWith("/")) ubicacion += "/";

        registry.addResourceHandler(AlmacenFotosService.URL_BASE + "**")
                .addResourceLocations(ubicacion);
    }


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(autorizacionInterceptor);
    }
}
