package ar.edu.utn.frba.ddsi.authentication.services.impl;

import ar.edu.utn.frba.ddsi.authentication.dto.eventos.CuentaInternaCreadaEvent;
import ar.edu.utn.frba.ddsi.authentication.dto.eventos.CuentaInternaEliminadaEvent;
import ar.edu.utn.frba.ddsi.authentication.dto.request.CuentaInternaRequest;
import ar.edu.utn.frba.ddsi.authentication.dto.response.CuentaInternaResponse;
import ar.edu.utn.frba.ddsi.authentication.exceptions.CuentaNoEncontradaException;
import ar.edu.utn.frba.ddsi.authentication.exceptions.EmailYaRegistradoException;
import ar.edu.utn.frba.ddsi.authentication.exceptions.OperacionNoPermitidaException;
import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;
import ar.edu.utn.frba.ddsi.authentication.models.factories.CuentaNueva;
import ar.edu.utn.frba.ddsi.authentication.models.factories.UsuarioFactory;
import ar.edu.utn.frba.ddsi.authentication.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.authentication.services.CuentaInternaService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Alta, listado y baja de cuentas ADMIN y CHOFER.
 *
 * <ul>
 *   <li>La contraseña la genera el sistema (como en los donantes importados) y viaja por evento a notificaciones,
 *       que la envía por email: la persona administradora nunca la ve.</li>
 *   <li>No se puede borrar la propia cuenta ni la última persona administradora: el sistema quedaría sin nadie
 *       que lo administre.</li>
 * </ul>
 */
@Service
public class CuentaInternaServiceImpl implements CuentaInternaService {

    public static final String CREADA = "auth.cuenta-interna.creada";
    public static final String ELIMINADA = "auth.cuenta-interna.eliminada";
    private static final Set<Rol> INTERNOS = Set.of(Rol.ADMIN, Rol.CHOFER);

    private final UsuarioRepository usuarioRepository;
    private final UsuarioFactory usuarioFactory;
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public CuentaInternaServiceImpl(UsuarioRepository usuarioRepository, UsuarioFactory usuarioFactory,
                                    RabbitTemplate rabbitTemplate,
                                    @Value("${donatrack.events.exchange}") String exchange) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioFactory = usuarioFactory;
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuentaInternaResponse> listar(Rol rol) {
        Set<Rol> roles = rol == null ? INTERNOS : Set.of(rol);
        return usuarioRepository.findByRolInOrderByEmailAsc(roles).stream()
                .filter(u -> INTERNOS.contains(u.getRol()))
                .map(CuentaInternaResponse::desde)
                .toList();
    }

    @Override
    @Transactional
    public CuentaInternaResponse crear(CuentaInternaRequest request) {
        if (!INTERNOS.contains(request.rol())) {
            throw new OperacionNoPermitidaException("Desde acá solo se crean cuentas de administración o de chofer.");
        }
        String email = UsuarioFactory.normalizarEmail(request.email());
        if (usuarioRepository.existsByEmail(email)) {
            throw new EmailYaRegistradoException(email);
        }
        CuentaNueva cuenta = usuarioFactory.crearCuentaInterna(email, request.nombre().trim(), request.rol());
        Usuario usuario;
        try {
            usuario = usuarioRepository.saveAndFlush(cuenta.usuario());
        } catch (DataIntegrityViolationException e) {
            throw new EmailYaRegistradoException(email);
        }
        // Si la publicación falla, la excepción revierte el alta (@Transactional): no queda una cuenta sin credenciales.
        rabbitTemplate.convertAndSend(exchange, CREADA, new CuentaInternaCreadaEvent(usuario.getId(), email,
                cuenta.passwordTemporal(), usuario.getRol(), usuario.getNombre()));
        return CuentaInternaResponse.desde(usuario);
    }

    @Override
    @Transactional
    public void eliminar(UUID id, UUID solicitante) {
        Usuario usuario = usuarioRepository.findById(id)
                .filter(u -> INTERNOS.contains(u.getRol()))
                .orElseThrow(CuentaNoEncontradaException::new);
        if (usuario.getId().equals(solicitante)) {
            throw new OperacionNoPermitidaException("No podés eliminar tu propia cuenta.");
        }
        if (usuario.getRol() == Rol.ADMIN && usuarioRepository.countByRol(Rol.ADMIN) <= 1) {
            throw new OperacionNoPermitidaException("Tiene que quedar al menos una persona administradora.");
        }
        usuarioRepository.delete(usuario);
        rabbitTemplate.convertAndSend(exchange, ELIMINADA, new CuentaInternaEliminadaEvent(usuario.getId(), usuario.getRol()));
    }
}
