package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.SubCategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.ISubCategoriaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ICategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ISubCategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.ISubCategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Transactional
@Service
@RequiredArgsConstructor
public class SubCategoriaService implements ISubCategoriaService {

  private final ISubCategoriaRepository subCategoriaRepository;
  private final ICategoriaRepository categoriaRepository;
  private final ISubCategoriaMapper mapper;

  @Override
  public List<SubCategoriaDTO> obtenerTodas() {
    return subCategoriaRepository.findAll()
        .stream()
        .map(mapper::toDTO)
        .toList();
  }

  @Override
  public List<SubCategoriaDTO> obtenerPorCategoria(Long categoriaId) {
    return subCategoriaRepository.findByCategoriaId(categoriaId)
        .stream()
        .map(mapper::toDTO)
        .toList();
  }

  @Override
  public SubCategoriaDTO obtenerPorId(Long id) {
    return mapper.toDTO(getOrThrow(id));
  }

  @Override
  public SubCategoriaDTO crear(SubCategoriaCreateDTO dto) {
    validarNombreUnico(dto.nombre());

    Categoria categoria = categoriaRepository.findById(dto.categoriaId())
        .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));

    SubCategoria subCategoria = mapper.toSubCategoria(dto);

    subCategoria.setCategoria(categoria);

    subCategoriaRepository.save(subCategoria);

    return mapper.toDTO(subCategoria);
  }

  @Override
  public SubCategoriaDTO actualizar(Long id, SubCategoriaUpdateDTO dto) {
    SubCategoria subCategoria = getOrThrow(id);

    validarNombreUnicoUpdate(dto.nombre(), id);

    Categoria categoria = categoriaRepository.findById(dto.categoriaId())
        .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));

    mapper.updateSubCategoria(dto, subCategoria);

    subCategoria.setCategoria(categoria);

    subCategoriaRepository.save(subCategoria);

    return mapper.toDTO(subCategoria);
  }

  @Override
  public void eliminar(Long id) {
    SubCategoria subCategoria = getOrThrow(id);

    subCategoriaRepository.delete(subCategoria);
  }

  private SubCategoria getOrThrow(Long id) {
    return subCategoriaRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró subcategoría con id " + id));
  }

  private void validarNombreUnico(String nombre) {
    if (subCategoriaRepository.existsByNombre(nombre)) {
      throw new BusinessException("Ya existe una subcategoría con ese nombre");
    }
  }

  private void validarNombreUnicoUpdate(String nombre, Long id) {
    subCategoriaRepository.findAll()
        .stream()
        .filter(sc -> sc.getNombre().equalsIgnoreCase(nombre))
        .filter(sc -> !sc.getId().equals(id))
        .findAny()
        .ifPresent(sc -> {
          throw new BusinessException("Ya existe una subcategoría con ese nombre");
        });
  }

}
