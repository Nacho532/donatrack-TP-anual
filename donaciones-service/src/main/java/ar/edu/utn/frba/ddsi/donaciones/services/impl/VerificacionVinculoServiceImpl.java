package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.CodigoVinculoEvent;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.VerificacionVinculo;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.VerificacionVinculoRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.VerificacionVinculoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Código de 6 dígitos (SecureRandom), válido 30 minutos y con 5 intentos. Se guarda el SHA-256 del código junto con la
 * cuenta (así el mismo código no sirve para otra cuenta). No es @Transactional a propósito: un intento fallido tiene que
 * quedar contado aunque después se lance la excepción.
 */
@Service
public class VerificacionVinculoServiceImpl implements VerificacionVinculoService {

    private static final Logger log = LoggerFactory.getLogger(VerificacionVinculoServiceImpl.class);

    public static final String ROUTING_KEY = "donaciones.vinculo.codigo";
    private static final int MINUTOS_VIGENCIA = 30;
    private static final ZoneId ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final SecureRandom AZAR = new SecureRandom();

    private final VerificacionVinculoRepository verificaciones;
    private final DonanteRepository donanteRepository;
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public VerificacionVinculoServiceImpl(VerificacionVinculoRepository verificaciones, DonanteRepository donanteRepository,
                                          RabbitTemplate rabbitTemplate,
                                          @Value("${donatrack.events.exchange}") String exchange) {
        this.verificaciones = verificaciones;
        this.donanteRepository = donanteRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @Override
    public void iniciar(PersonaDonante perfil, UUID usuarioId, String email) {
        String codigo = String.format("%06d", AZAR.nextInt(1_000_000));
        VerificacionVinculo verificacion = verificaciones.findByDonanteId(perfil.getId())
                .orElseGet(() -> new VerificacionVinculo(perfil.getId()));
        verificacion.renovar(usuarioId, email, hash(codigo, usuarioId), ahora().plusMinutes(MINUTOS_VIGENCIA));
        verificaciones.save(verificacion);
        String nombre = perfil.getNombre() != null ? perfil.getNombre() : perfil.getRazonSocial();
        rabbitTemplate.convertAndSend(exchange, ROUTING_KEY, new CodigoVinculoEvent(email, nombre, codigo, MINUTOS_VIGENCIA));
        log.info("Código de verificación enviado para vincular la cuenta {} con el donante {}", usuarioId, perfil.getId());
    }

    @Override
    public Long verificar(UUID usuarioId, String codigo) {
        VerificacionVinculo verificacion = pendiente(usuarioId);
        if (verificacion.vencida(ahora())) {
            throw new BusinessException("El código venció. Pedí uno nuevo.");
        }
        if (verificacion.agotada()) {
            throw new BusinessException("Superaste la cantidad de intentos. Pedí un código nuevo.");
        }
        String limpio = codigo == null ? "" : codigo.replaceAll("\\s", "");
        boolean correcto = verificacion.coincide(hash(limpio, usuarioId));
        verificaciones.save(verificacion); // el intento queda contado
        if (!correcto) {
            throw new BusinessException("El código no es correcto. Revisá el email que te enviamos.");
        }
        PersonaDonante donante = donanteRepository.findById(verificacion.getDonanteId())
                .orElseThrow(() -> new BusinessException("El perfil ya no existe. Comunicate con UTN Solidaria."));
        if (donante.getUsuarioId() != null && !donante.getUsuarioId().equals(usuarioId)) {
            throw new BusinessException("Ese perfil ya está vinculado a otra cuenta. Comunicate con UTN Solidaria.");
        }
        donante.setUsuarioId(usuarioId);
        donanteRepository.save(donante);
        verificaciones.delete(verificacion);
        return donante.getId();
    }

    @Override
    public void reenviar(UUID usuarioId) {
        VerificacionVinculo verificacion = pendiente(usuarioId);
        PersonaDonante donante = donanteRepository.findById(verificacion.getDonanteId())
                .orElseThrow(() -> new BusinessException("El perfil ya no existe. Comunicate con UTN Solidaria."));
        iniciar(donante, usuarioId, verificacion.getEmail());
    }

    private VerificacionVinculo pendiente(UUID usuarioId) {
        return verificaciones.findFirstByUsuarioIdOrderByIdDesc(usuarioId)
                .orElseThrow(() -> new BusinessException("No hay una verificación pendiente para tu cuenta."));
    }

    private static LocalDateTime ahora() {
        return LocalDateTime.now(ARGENTINA);
    }

    private static String hash(String codigo, UUID usuarioId) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((codigo + ":" + usuarioId).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
