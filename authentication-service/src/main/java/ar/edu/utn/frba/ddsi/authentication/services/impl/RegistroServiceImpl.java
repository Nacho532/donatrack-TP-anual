package ar.edu.utn.frba.ddsi.authentication.services.impl;

import ar.edu.utn.frba.ddsi.authentication.dto.request.RegistroRequest;
import ar.edu.utn.frba.ddsi.authentication.dto.response.UsuarioResponse;
import ar.edu.utn.frba.ddsi.authentication.exceptions.BajaNoPermitidaException;
import ar.edu.utn.frba.ddsi.authentication.exceptions.EmailYaRegistradoException;
import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.authentication.models.factories.UsuarioFactory;
import ar.edu.utn.frba.ddsi.authentication.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.authentication.services.RegistroService;
import org.springframework.dao.DataIntegrityViolationException;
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
        try {
            // saveAndFlush: el INSERT se ejecuta acá y no al commit, así el error se puede traducir.
            return UsuarioResponse.desde(usuarioRepository.saveAndFlush(usuario));
        } catch (DataIntegrityViolationException e) {
            // Dos registros simultáneos con el mismo email pasan el existsByEmail; el índice único de la
            // base rechaza el segundo. Se responde igual que si el email ya existía (409) y no un 500.
            throw new EmailYaRegistradoException(email);
        }
    }

    @Override
    @Transactional
    public void eliminar(UUID id) {
        // Idempotente: si no existe no hay nada que deshacer (204)
        usuarioRepository.findById(id).ifPresent(usuario -> {
            if (!usuario.getRol().esAutoRegistrable()) {
                throw new BajaNoPermitidaException(usuario.getRol());
            }
            usuarioRepository.delete(usuario);
        });
    }
}
