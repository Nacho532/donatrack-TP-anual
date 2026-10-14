package ar.edu.utn.frba.ddsi.authentication.services;

import ar.edu.utn.frba.ddsi.authentication.dto.request.RegistroRequest;
import ar.edu.utn.frba.ddsi.authentication.dto.response.UsuarioResponse;

public interface RegistroService {

    UsuarioResponse registrar(RegistroRequest request);
}
