package ar.edu.utn.frba.ddsi.authentication.models.entities;

import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/** Credenciales de acceso de una persona usuaria de DonaTrack. */
@Entity
@Table(name = "usuario")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // requerido por JPA
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false)
    private Rol rol;

    /** Nombre para mostrar; lo tienen las cuentas internas (ADMIN, CHOFER). Las de donantes y entidades lo guardan en donaciones. */
    @Column(name = "nombre", length = 100)
    private String nombre;

    public Usuario(String email, String passwordHash, Rol rol) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.rol = rol;
    }

    public Usuario(String email, String passwordHash, Rol rol, String nombre) {
        this(email, passwordHash, rol);
        this.nombre = nombre;
    }

    /** Recibe el hash ya calculado: la entidad no conoce el algoritmo (lo aplica quien la usa, con el PasswordEncoder). */
    public void cambiarPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
