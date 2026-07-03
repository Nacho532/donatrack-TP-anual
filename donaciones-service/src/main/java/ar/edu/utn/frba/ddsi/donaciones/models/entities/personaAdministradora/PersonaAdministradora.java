package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaAdministradora;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonaAdministradora {
    private Long id;
    private String nombre;
    private String email;

    public PersonaAdministradora(Long id, String nombre, String email) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
    }
}
