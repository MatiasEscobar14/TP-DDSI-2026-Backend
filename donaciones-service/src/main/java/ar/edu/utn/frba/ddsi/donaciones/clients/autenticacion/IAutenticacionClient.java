package ar.edu.utn.frba.ddsi.donaciones.clients.autenticacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.autenticacion.RegistroUsuarioClientDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.autenticacion.UsuarioRegistradoDTO;

public interface IAutenticacionClient {
    UsuarioRegistradoDTO registrarUsuario(RegistroUsuarioClientDTO solicitudRegistro);
}
