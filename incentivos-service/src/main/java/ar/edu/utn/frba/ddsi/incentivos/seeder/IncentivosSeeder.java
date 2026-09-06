package ar.edu.utn.frba.ddsi.incentivos.seeder;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria.Colaborador;
import ar.edu.utn.frba.ddsi.incentivos.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class IncentivosSeeder implements CommandLineRunner {

    private final IDonanteRepository donanteRepository;

    public IncentivosSeeder(IDonanteRepository donanteRepository) {
        this.donanteRepository = donanteRepository;
    }

    @Override
    public void run(String... args) {
        /*Donante donante1 = new Donante(1L, new Colaborador());
        donante1.setNombre("Juan Perez");
        donante1.setContactos(List.of(new Contacto("nagarcia@frba.utn.edu.ar", TipoContacto.CORREO, true)));

        Donante donante2 = new Donante(2L, new Colaborador());
        donante2.setNombre("Maria Garcia");
        donante2.setContactos(List.of(new Contacto("541198765432", TipoContacto.WHATSAPP, true)));

        donanteRepository.guardarDonante(donante1);
        donanteRepository.guardarDonante(donante2);*/
    }
}
