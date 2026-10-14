package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaHumanaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaJuridicaDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = {IContactoMapper.class},
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface IDonanteMapper extends IContactoMapperHelper {

    //MAPEO REST PERSONA HUMANA

    // usuarioId lo asigna el service desde el token, no desde el body
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "usuarioId", ignore = true)
    @Mapping(target = "ubicacion", ignore = true)
    PersonaHumana dtoToHumana(PersonaHumanaCreateDTO dto);

    PersonaHumanaDTO humanaToDTO(PersonaHumana persona);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateHumana(PersonaHumanaUpdateDTO dto, @MappingTarget PersonaHumana persona);

    //MAPEO REST PERSONA JURIDICA

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "usuarioId", ignore = true)
    PersonaJuridica dtoToJuridica(PersonaJuridicaCreateDTO dto);

    PersonaJuridicaDTO juridicaToDTO(PersonaJuridica persona);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateJuridica(PersonaJuridicaUpdateDTO dto, @MappingTarget PersonaJuridica persona);

    // REPRESENTANTES

    Representante dtoToRepresentante(RepresentanteDTO dto);

    RepresentanteDTO representanteToDTO(Representante representante);

    //MAPEO IMPORTACION CSV
    @Mapping(target = "nombre", source = "nombreORazonSocial")
    @Mapping(target = "tipoDocumento", expression = "java(mapTipoDocumento(dto.getTipoDocumento()))")
    @Mapping(target = "nroDocumento", source = "documento")
    @Mapping(target = "apellido", ignore = true)
    @Mapping(target = "fechaDeNacimiento", ignore = true)
    @Mapping(target = "genero", ignore = true)
    @Mapping(target = "ubicacion", ignore = true)
    @Mapping(target = "contactos", ignore = true)
    @Mapping(target = "usuarioId", ignore = true)
    PersonaHumana toHumana(RegistroDonanteDTO dto);

    @Mapping(target = "razonSocial", source = "nombreORazonSocial")
    @Mapping(target = "tipoDocumento", expression = "java(mapTipoDocumento(dto.getTipoDocumento()))")
    @Mapping(target = "nroDocumento", source = "documento")
    @Mapping(target = "tipoOrganizacion", ignore = true)
    @Mapping(target = "rubro", ignore = true)
    @Mapping(target = "contactos", ignore = true)
    @Mapping(target = "representantes", ignore = true)
    @Mapping(target = "usuarioId", ignore = true)
    PersonaJuridica toJuridica(RegistroDonanteDTO dto);

    //HELPERS

    @AfterMapping
    default void completar(@MappingTarget PersonaHumana humana, RegistroDonanteDTO dto) {
        mapContactos(dto.getEmail(), dto.getTelefono())
            .forEach(humana::addContact);
    }

    @AfterMapping
    default void completar(@MappingTarget PersonaJuridica juridica, RegistroDonanteDTO dto) {
        mapContactos(dto.getEmail(), dto.getTelefono())
            .forEach(juridica::addContact);
    }


    default TipoDoc mapTipoDocumento(String tipoDoc) {
        String normalizado = tipoDoc.trim().toUpperCase();

        if (normalizado.equals("DNI") || normalizado.equals("DOCUMENTO")) {
            return TipoDoc.DNI;
        }

        if (normalizado.equals("CUIT")) {
            return TipoDoc.CUIT;
        }

        if (normalizado.equals("PASAPORTE")) {
            return TipoDoc.PASAPORTE;
        }

        throw new RuntimeException("TipoDoc inválido: " + tipoDoc);
    }
}
