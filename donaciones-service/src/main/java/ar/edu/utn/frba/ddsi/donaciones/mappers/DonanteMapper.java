package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Component
//@Mapper(componentModel = "spring")
public class DonanteMapper {

    public PersonaHumana toHumana(RegistroDonanteDTO dto){
        Contacto email = new Contacto(dto.getEmail(), TipoContacto.CORREO);
        Contacto whatsapp = new Contacto(dto.getTelefono(), TipoContacto.WHATSAPP);

        PersonaHumana humana = new PersonaHumana(dto.getNombreORazonSocial(),
                mapTipoDocumento(dto.getTipoDoc()),
                dto.getDocumento());

        humana.addContacts(email, whatsapp);
        return humana;
    }

    public PersonaJuridica toJuridica(RegistroDonanteDTO dto){
        Contacto email = new Contacto(dto.getEmail(), TipoContacto.CORREO);
        Contacto whatsapp = new Contacto(dto.getTelefono(), TipoContacto.WHATSAPP);

        PersonaJuridica juridica = new PersonaJuridica(dto.getNombreORazonSocial(),
                mapTipoDocumento(dto.getTipoDoc()),
                dto.getDocumento());

        juridica.addContacts(email, whatsapp);
        return juridica;
    }

    private TipoDoc mapTipoDocumento(String tipoDoc) {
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
