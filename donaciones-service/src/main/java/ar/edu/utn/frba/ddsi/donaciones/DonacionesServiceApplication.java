package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonanteService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

@SpringBootApplication
public class DonacionesServiceApplication {
    public static void main(String[] args) {

        SpringApplication.run(DonacionesServiceApplication.class, args);
    }

}
