package ar.edu.utn.frba.ddsi.authentication.services.impl;

import ar.edu.utn.frba.ddsi.authentication.dto.request.CambioPasswordRequest;
import ar.edu.utn.frba.ddsi.authentication.exceptions.CuentaNoEncontradaException;
import ar.edu.utn.frba.ddsi.authentication.exceptions.OperacionNoPermitidaException;
import ar.edu.utn.frba.ddsi.authentication.exceptions.PasswordActualIncorrectaException;
import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.authentication.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.authentication.services.MiCuentaService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Cambio de la propia contraseña (sirve, por ejemplo, para reemplazar la temporal que llegó por email). */
@Service
public class MiCuentaServiceImpl implements MiCuentaService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public MiCuentaServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void cambiarPassword(UUID usuarioId, CambioPasswordRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow(CuentaNoEncontradaException::new);
        if (!passwordEncoder.matches(request.actual(), usuario.getPasswordHash())) {
            throw new PasswordActualIncorrectaException();
        }
        if (request.actual().equals(request.nueva())) {
            throw new OperacionNoPermitidaException("La contraseña nueva tiene que ser distinta de la actual.");
        }
        usuario.cambiarPasswordHash(passwordEncoder.encode(request.nueva()));
    }
}
