  package ar.edu.utn.frba.ddsi.donaciones.mappers;

  import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
  import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadUpdateDTO;
  import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
  import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
  import org.mapstruct.Mapper;
  import org.mapstruct.Mapping;
  import org.mapstruct.MappingTarget;
  import org.mapstruct.NullValuePropertyMappingStrategy;

  @Mapper(componentModel = "spring", uses = {ISubCategoriaMapper.class}, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  public interface INecesidadMapper {
    @Mapping(target = "completada", constant = "false")
    @Mapping(target = "cantidadSatisfecha", constant = "0")
    @Mapping(target = "subCategoria", ignore = true)
    Necesidad toNecesidad(NecesidadCreateDTO dto);

    @Mapping(target = "entidadBeneficiariaId", source = "entidadBeneficiaria.id")
    @Mapping(target = "entidadBeneficiaria", source = "entidadBeneficiaria.razonSocial")
    NecesidadDTO toDTO(Necesidad necesidad);

    @Mapping(target = "subCategoria", ignore = true)
    void update(NecesidadUpdateDTO dto, @MappingTarget Necesidad necesidad
    );
  }
