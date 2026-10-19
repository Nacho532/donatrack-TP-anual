package ar.edu.utn.frba.ddsi.authentication.services;

import ar.edu.utn.frba.ddsi.authentication.dto.request.RegistroRequest;
import ar.edu.utn.frba.ddsi.authentication.dto.response.UsuarioResponse;

import java.util.UUID;

public interface RegistroService {

    UsuarioResponse registrar(RegistroRequest request);

    /** Deshace un registro cuando falla el alta del perfil en otro servicio (compensación). */
    void eliminar(UUID id);
}
