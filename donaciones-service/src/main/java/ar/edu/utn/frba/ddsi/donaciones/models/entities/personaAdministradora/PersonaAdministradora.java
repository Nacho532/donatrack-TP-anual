package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaAdministradora;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "persona_administradora")
public class PersonaAdministradora {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", length = 100)
    private String nombre;

    @Column(name = "email", nullable = false)
    private String email;

    /** Cuenta ADMIN de authentication-service (F24). Null en las cargadas a mano antes del vínculo. */
    @Column(name = "usuario_id", unique = true)
    private UUID usuarioId;

    public PersonaAdministradora(Long id, String nombre, String email) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
    }
}

