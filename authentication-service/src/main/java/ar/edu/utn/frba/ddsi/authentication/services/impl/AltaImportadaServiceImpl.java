package ar.edu.utn.frba.ddsi.authentication.services.impl;

import ar.edu.utn.frba.ddsi.authentication.dto.eventos.DonanteImportadoEvent;
import ar.edu.utn.frba.ddsi.authentication.dto.eventos.UsuarioCreadoEvent;
import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;
import ar.edu.utn.frba.ddsi.authentication.models.factories.CuentaNueva;
import ar.edu.utn.frba.ddsi.authentication.models.factories.UsuarioFactory;
import ar.edu.utn.frba.ddsi.authentication.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.authentication.services.AltaImportadaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/**
 * Crea la cuenta DONANTE de un donante importado y avisa con el evento auth.usuario.creado.
 *
 * <p>Idempotente: si el email ya tiene cuenta (porque se registró solo, o porque el evento llegó
 * repetido) no se crea otra ni se publica nada.</p>
 */
@Service
public class AltaImportadaServiceImpl implements AltaImportadaService {

    private static final Logger log = LoggerFactory.getLogger(AltaImportadaServiceImpl.class);

    /** Routing key del evento; donaciones y notificaciones atan sus colas a esta misma clave. */
    public static final String ROUTING_KEY = "auth.usuario.creado";

    private final UsuarioRepository usuarioRepository;
    private final UsuarioFactory usuarioFactory;
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public AltaImportadaServiceImpl(UsuarioRepository usuarioRepository, UsuarioFactory usuarioFactory,
                                    RabbitTemplate rabbitTemplate,
                                    @Value("${donatrack.events.exchange}") String exchange) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioFactory = usuarioFactory;
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @Override
    public void crearCuenta(DonanteImportadoEvent evento) {
        String email = UsuarioFactory.normalizarEmail(evento.email());
        if (usuarioRepository.existsByEmail(email)) {
            log.info("El email {} ya tiene cuenta; no se crea otra para el donante {}", email, evento.donanteId());
            return;
        }

        CuentaNueva cuenta = usuarioFactory.crearConPasswordTemporal(email, Rol.DONANTE);
        Usuario usuario;
        try {
            usuario = usuarioRepository.saveAndFlush(cuenta.usuario());
        } catch (DataIntegrityViolationException e) {
            log.info("El email {} se registró al mismo tiempo por otra vía; se omite", email);
            return;
        }

        // Si esto falla, la excepción sube y el listener reintenta; en el reintento el email ya existe
        // y no se vuelve a publicar. Cubrir ese caso requiere un Transactional Outbox (entrega 6).
        rabbitTemplate.convertAndSend(exchange, ROUTING_KEY,
                new UsuarioCreadoEvent(usuario.getId(), evento.donanteId(), email, cuenta.passwordTemporal(),
                        evento.importacionId()));
        log.info("Cuenta {} creada para el donante importado {}", usuario.getId(), evento.donanteId());
    }
}
