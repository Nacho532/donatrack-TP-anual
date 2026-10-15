package ar.edu.utn.frba.ddsi.authentication.services.impl;

import ar.edu.utn.frba.ddsi.authentication.dto.request.LoginRequest;
import ar.edu.utn.frba.ddsi.authentication.dto.response.LoginResponse;
import ar.edu.utn.frba.ddsi.authentication.exceptions.CredencialesInvalidasException;
import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.authentication.models.factories.UsuarioFactory;
import ar.edu.utn.frba.ddsi.authentication.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.authentication.security.TokenService;
import ar.edu.utn.frba.ddsi.authentication.services.LoginService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginServiceImpl implements LoginService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public LoginServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(UsuarioFactory.normalizarEmail(request.email()))
                .orElseThrow(CredencialesInvalidasException::new);

        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException();
        }

        return new LoginResponse(tokenService.generar(usuario), usuario.getId(), usuario.getRol());
    }
}
