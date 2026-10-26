package ar.edu.utn.frba.ddsi.donaciones.observers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;

import java.util.UUID;

/**
 * Se avisa por cada donante sin cuenta en authentication-service que hay que darle una: los importados por CSV
 * (con importacionId) y los que registra la persona administradora en el depósito (importacionId null).
 */
public interface ObservadorImportacionDonante {
    void donanteImportadoSinCuenta(PersonaDonante donante, String email, UUID importacionId);
}
