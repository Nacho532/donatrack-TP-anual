package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Código pendiente para vincular una cuenta nueva con un perfil que ya existía sin cuenta (importado por CSV o cargado
 * en el depósito). Coincidir en documento y email no alcanza: hay que demostrar que el email es propio (F21).
 *
 * <p>Uno por perfil (donanteId único): un pedido nuevo reemplaza el anterior. Se guarda solo el hash del código.</p>
 */
@Entity
@Table(name = "verificacion_vinculo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VerificacionVinculo {

    public static final int MAX_INTENTOS = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "donante_id", nullable = false, unique = true)
    private Long donanteId;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "codigo_hash", nullable = false, length = 64)
    private String codigoHash;

    @Column(name = "vence", nullable = false)
    private LocalDateTime vence;

    @Column(name = "intentos", nullable = false)
    private int intentos;

    public VerificacionVinculo(Long donanteId) {
        this.donanteId = donanteId;
    }

    /** Código nuevo (primer pedido o reenvío): vuelve a contar los intentos. */
    public void renovar(UUID usuarioId, String email, String codigoHash, LocalDateTime vence) {
        this.usuarioId = usuarioId;
        this.email = email;
        this.codigoHash = codigoHash;
        this.vence = vence;
        this.intentos = 0;
    }

    public boolean vencida(LocalDateTime ahora) {
        return ahora.isAfter(vence);
    }

    public boolean agotada() {
        return intentos >= MAX_INTENTOS;
    }

    /** Cuenta el intento y compara en tiempo constante. */
    public boolean coincide(String hash) {
        intentos++;
        return MessageDigest.isEqual(codigoHash.getBytes(StandardCharsets.UTF_8), hash.getBytes(StandardCharsets.UTF_8));
    }
}
