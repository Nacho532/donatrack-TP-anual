package ar.edu.utn.frba.ddsi.incentivos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class IncentivosServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(IncentivosServiceApplication.class, args);
	}

}
