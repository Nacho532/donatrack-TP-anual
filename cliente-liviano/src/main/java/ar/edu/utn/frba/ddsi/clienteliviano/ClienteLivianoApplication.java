
package ar.edu.utn.frba.ddsi.clienteliviano;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class ClienteLivianoApplication {
    public static void main(String[] args) {
        SpringApplication.run(ClienteLivianoApplication.class, args);
    }
}