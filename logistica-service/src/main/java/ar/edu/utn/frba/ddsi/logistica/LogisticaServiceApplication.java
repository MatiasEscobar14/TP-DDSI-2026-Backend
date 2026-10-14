package ar.edu.utn.frba.ddsi.logistica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication

@ComponentScan(basePackages = {
		"ar.edu.utn.frba.ddsi.logistica",
		"ar.edu.utn.frba.ddsi.common" // <-- Esto le indica que también escanee la librería compartida
})
public class LogisticaServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(LogisticaServiceApplication.class, args);
	}

}
