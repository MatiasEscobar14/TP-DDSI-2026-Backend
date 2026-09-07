package ar.edu.utn.frba.ddsi.incentivos.repositories.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IDonanteRepository extends JpaRepository<Donante, Long> {
}
