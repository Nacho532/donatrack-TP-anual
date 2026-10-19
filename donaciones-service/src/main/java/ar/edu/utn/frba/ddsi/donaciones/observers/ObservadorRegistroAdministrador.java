package ar.edu.utn.frba.ddsi.donaciones.observers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaAdministradora.PersonaAdministradora;

public interface ObservadorRegistroAdministrador {
    void administradorRegistrado(PersonaAdministradora administrador);
}
