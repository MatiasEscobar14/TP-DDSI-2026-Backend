package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IDonacionRepository extends JpaRepository<Donacion, Long> {

  /*Donacion save(Donacion donacion);

  Optional<Donacion> findById(Long id);

  List<Donacion> findAll();

  void delete(Donacion donacion);

  boolean existsById(Long id);

  List<Donacion> findDonacionesPendientes();*/
}