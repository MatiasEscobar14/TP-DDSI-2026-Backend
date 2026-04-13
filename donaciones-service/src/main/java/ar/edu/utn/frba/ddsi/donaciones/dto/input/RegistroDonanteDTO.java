package ar.edu.utn.frba.ddsi.donaciones.dto.input;

import lombok.Data;

@Data
public class RegistroDonanteDTO {
  String tipoPersona;
  String tipoDoc;
  String documento;
  String nombreORazonSocial;
  String email;
  String telefono;
}
