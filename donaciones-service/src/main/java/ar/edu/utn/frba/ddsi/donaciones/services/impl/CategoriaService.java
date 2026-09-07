package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.CategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.ICategoriaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.impl.CategoriaRepositoryInMemory;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ICategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ICategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService implements ICategoriaService {

  private final CategoriaRepositoryInMemory repository;
  private final ICategoriaRepository categoriaRepository;
  private final ICategoriaMapper mapper;

  @Override
  public List<CategoriaDTO> obtenerTodas() {
    return repository.findAll()
        .stream()
        .map(mapper::toDTO)
        .toList();
  }

  @Override
  public CategoriaDTO obtenerPorId(Long id) {
    return mapper.toDTO(getCategoriaOrThrow(id));
  }

  @Override
  public CategoriaDTO crear(CategoriaCreateDTO dto) {

    validateNombreUnico(dto.nombre());

    Categoria categoria = mapper.toCategoria(dto);

    categoriaRepository.save(categoria);

    return mapper.toDTO(categoria);
  }

  @Override
  public CategoriaDTO actualizar(Long id, CategoriaUpdateDTO dto) {

    Categoria categoria = getCategoriaOrThrow(id);

    validateNombreUnicoUpdate(dto.nombre(), categoria.getId());

    mapper.updateCategoria(dto, categoria);

    repository.save(categoria);

    return mapper.toDTO(categoria);
  }

  @Override
  public void eliminar(Long id) {

    Categoria categoria = getCategoriaOrThrow(id);

    repository.delete(categoria);
  }

  private Categoria getCategoriaOrThrow(Long id) {

    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró categoría con id " + id));
  }

  private void validateNombreUnico(String nombre) {

    if (repository.existsByNombre(nombre)) {
      throw new BusinessException("Ya existe una categoría con ese nombre");
    }
  }

  private void validateNombreUnicoUpdate(String nombre, Long categoriaId) {
    repository.findAll()
        .stream()
        .filter(c -> c.getNombre().equalsIgnoreCase(nombre))
        .filter(c -> !c.getId().equals(categoriaId))
        .findAny()
        .ifPresent(c -> { throw new BusinessException("Ya existe una categoría con ese nombre");});
  }
}