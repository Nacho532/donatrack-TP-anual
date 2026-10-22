package ar.edu.utn.frba.ddsi.donaciones.observers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;

import java.util.UUID;

/** Se avisa por cada donante importado por CSV que todavía no tiene cuenta en authentication-service. */
public interface ObservadorImportacionDonante {
    void donanteImportadoSinCuenta(PersonaDonante donante, String email, UUID importacionId);
}
