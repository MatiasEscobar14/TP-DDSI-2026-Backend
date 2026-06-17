package ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;

import java.util.List;
import java.util.Optional;

public interface IDonacionRepository {

  Donacion save(Donacion donacion);

  Optional<Donacion> findById(Long id);

  List<Donacion> findAll();

  void delete(Donacion donacion);

  boolean existsById(Long id);

  List<Donacion> findDonacionesPendientes();
}