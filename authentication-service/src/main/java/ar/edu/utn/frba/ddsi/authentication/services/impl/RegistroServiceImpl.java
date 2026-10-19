package ar.edu.utn.frba.ddsi.authentication.services.impl;

import ar.edu.utn.frba.ddsi.authentication.dto.request.RegistroRequest;
import ar.edu.utn.frba.ddsi.authentication.dto.response.UsuarioResponse;
import ar.edu.utn.frba.ddsi.authentication.exceptions.EmailYaRegistradoException;
import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.authentication.models.factories.UsuarioFactory;
import ar.edu.utn.frba.ddsi.authentication.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.authentication.services.RegistroService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RegistroServiceImpl implements RegistroService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioFactory usuarioFactory;

    public RegistroServiceImpl(UsuarioRepository usuarioRepository, UsuarioFactory usuarioFactory) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioFactory = usuarioFactory;
    }

    @Override
    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        String email = UsuarioFactory.normalizarEmail(request.email());
        if (usuarioRepository.existsByEmail(email)) {
            throw new EmailYaRegistradoException(email);
        }

        Usuario usuario = usuarioFactory.crearParaRegistro(email, request.password(), request.rol());
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public void eliminar(UUID id) {
        usuarioRepository.deleteById(id);
    }
}
