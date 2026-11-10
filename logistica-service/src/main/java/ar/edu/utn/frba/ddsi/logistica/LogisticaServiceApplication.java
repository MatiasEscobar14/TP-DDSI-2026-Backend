package ar.edu.utn.frba.ddsi.logistica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableAsync
@ComponentScan(basePackages = {
		"ar.edu.utn.frba.ddsi.logistica",
		"ar.edu.utn.frba.ddsi.common"
})
public class LogisticaServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(LogisticaServiceApplication.class, args);
	}

}
