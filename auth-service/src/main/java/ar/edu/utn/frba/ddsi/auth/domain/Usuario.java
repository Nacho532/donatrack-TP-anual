package ar.edu.utn.frba.ddsi.auth.domain;

import ar.edu.utn.frba.ddsi.auth.enums.Rol;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class Usuario {
    private UUID uuid;
    private String mail;
    private String hash_password;
    private Rol rol;
    private boolean activo;
    private LocalDateTime fecha_cracion;
}
