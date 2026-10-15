package ar.edu.utn.frba.ddsi.ssr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

/** Cliente liviano (SSR): no tiene base de datos, todos los datos salen de las APIs de los servicios. */
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
public class SsrApplication {
    public static void main(String[] args) {
        SpringApplication.run(SsrApplication.class, args);
    }
}
