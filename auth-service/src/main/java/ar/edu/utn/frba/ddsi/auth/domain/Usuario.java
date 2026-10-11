package ar.edu.utn.frba.ddsi.auth.domain;

import ar.edu.utn.frba.ddsi.auth.enums.Rol;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity(name = "usuario")
public class Usuario {
    @Id
    private UUID uuid;

    private String mail;
    private String hash_password;
    private Rol rol;
    private boolean activo;
    private LocalDateTime fecha_cracion;
}
