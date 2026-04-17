package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface IDonanteImportMapper extends IContactoMapperHelper {

    @Mapping(target = "nombre", source = "nombreORazonSocial")
    @Mapping(target = "tipoDocumento", expression = "java(mapTipoDocumento(dto.getTipoDocumento()))")
    @Mapping(target = "nroDocumento", source = "documento")
    @Mapping(target = "apellido", ignore = true)
    @Mapping(target = "edad", ignore = true)
    @Mapping(target = "genero", ignore = true)
    @Mapping(target = "ubicacion", ignore = true)
    @Mapping(target = "contactos", ignore = true)
    PersonaHumana toHumana(RegistroDonanteDTO dto);


    @Mapping(target = "razonSocial", source = "nombreORazonSocial")
    @Mapping(target = "tipoDocumento", expression = "java(mapTipoDocumento(dto.getTipoDocumento()))")
    @Mapping(target = "nroDocumento", source = "documento")
    @Mapping(target = "tipoOrganizacion", ignore = true)
    @Mapping(target = "rubro", ignore = true)
    @Mapping(target = "contactos", ignore = true)
    @Mapping(target = "representantes", ignore = true)
    PersonaJuridica toJuridica(RegistroDonanteDTO dto);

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
