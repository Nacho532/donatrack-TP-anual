package ar.edu.utn.frba.ddsi.authentication.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Transactional Outbox (bonus de la Entrega 6): el evento se guarda en la misma transacción que la cuenta y se
 * publica después. Si RabbitMQ no está, la cuenta igual queda creada y el evento sale cuando vuelva.
 *
 * <p>Se guarda el mensaje ya convertido (cuerpo JSON, content-type y tipo), así la publicación no depende de las clases
 * de los eventos.</p>
 */
@Entity
@Table(name = "evento_pendiente")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventoPendiente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "routing_key", nullable = false)
    private String routingKey;

    @Lob
    @Column(name = "cuerpo", nullable = false, columnDefinition = "LONGBLOB")
    private byte[] cuerpo;

    @Column(name = "tipo_contenido")
    private String tipoContenido;

    /** Header __TypeId__ que agrega el converter de Jackson. */
    @Column(name = "tipo_java")
    private String tipoJava;

    @Column(name = "creado", nullable = false)
    private LocalDateTime creado;

    @Column(name = "enviado")
    private LocalDateTime enviado;

    public EventoPendiente(String routingKey, byte[] cuerpo, String tipoContenido, String tipoJava) {
        this.routingKey = routingKey;
        this.cuerpo = cuerpo;
        this.tipoContenido = tipoContenido;
        this.tipoJava = tipoJava;
        this.creado = LocalDateTime.now();
    }

    public void marcarEnviado() {
        this.enviado = LocalDateTime.now();
    }
}
