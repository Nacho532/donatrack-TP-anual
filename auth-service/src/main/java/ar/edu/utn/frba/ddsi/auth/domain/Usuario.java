package ar.edu.utn.frba.ddsi.auth.domain;

import ar.edu.utn.frba.ddsi.auth.enums.Rol;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Table(name = "usuario")
@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @Setter
    @Column(name = "mail",unique = true,nullable = false)
    private String mail;

    @Setter
    @Column(name = "hash_password",nullable = false)
    private String hashPassword;

    @Column(name = "rol",nullable = false)
    @Enumerated(EnumType.STRING)
    private Rol rol;

    @Setter
    @Column(name = "activo", nullable = false)
    private boolean activo;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @Column(name = "usuario_id")
    private Long usuarioId;

    public Usuario(String mail, String hashPassword, Rol rol, Long usuarioId) {
        this.mail = mail;
        this.hashPassword = hashPassword;
        this.rol = rol;
        this.usuarioId = usuarioId;
        this.activo = true;
        this.fechaCreacion = Instant.now();
    }
}
