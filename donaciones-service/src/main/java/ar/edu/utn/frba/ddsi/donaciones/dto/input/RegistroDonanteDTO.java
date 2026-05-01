package ar.edu.utn.frba.ddsi.donaciones.dto.input;

import lombok.Data;

import java.util.stream.Stream;

@Data
public class RegistroDonanteDTO {
  String tipoPersona;
  String tipoDocumento;
  String documento;
  String nombreORazonSocial;
  String email;
  String telefono;
//TODO
  public boolean isAnyNull() {
    return Stream.of(tipoPersona, tipoDocumento, documento, nombreORazonSocial, email, telefono)
            .anyMatch(v -> v == null || v.trim().isEmpty());
  }

  public boolean esHumana() {
    return "HUMANA".equalsIgnoreCase(this.tipoPersona);
  }

  public boolean esJuridica() {
    return "JURIDICA".equalsIgnoreCase(this.tipoPersona);
  }
}
