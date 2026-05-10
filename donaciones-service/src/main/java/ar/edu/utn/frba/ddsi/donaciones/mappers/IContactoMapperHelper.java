package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
// TODO
public interface IContactoMapperHelper {

  default List<Contacto> mapContactos(String email, String telefono) {
    List<Contacto> contactos = new ArrayList<>();

    crearContacto(email, TipoContacto.CORREO).ifPresent(contactos::add);
    crearContacto(telefono, TipoContacto.WHATSAPP).ifPresent(contactos::add);

    return contactos;
  }

  default Optional<Contacto> crearContacto(String valor, TipoContacto tipo) {
    return esValido(valor)
        ? Optional.of(new Contacto(valor.trim(), tipo))
        : Optional.empty();
  }

  default boolean esValido(String valor) {
    return valor != null && !valor.trim().isEmpty();
  }
}