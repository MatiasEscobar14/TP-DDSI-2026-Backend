package ar.edu.utn.frba.ddsi.donaciones.clients.autenticacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.autenticacion.RegistroUsuarioClientDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.autenticacion.UsuarioRegistradoDTO;

import java.util.List;

public interface IAutenticacionClient {
    UsuarioRegistradoDTO registrarUsuario(RegistroUsuarioClientDTO solicitudRegistro);

    List<UsuarioRegistradoDTO> registrarUsuariosMasivo(List<RegistroUsuarioClientDTO> solicitudesRegistro);
}
